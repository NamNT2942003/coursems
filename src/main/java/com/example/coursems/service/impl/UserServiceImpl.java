package com.example.coursems.service.impl;

import com.example.coursems.dto.request.*;
import com.example.coursems.dto.response.*;
import com.example.coursems.entities.Enrollment;
import com.example.coursems.entities.RefreshToken;
import com.example.coursems.entities.Role;
import com.example.coursems.entities.User;
import com.example.coursems.exception.*;
import com.example.coursems.mapper.UserMapper;
import com.example.coursems.repository.*;
import com.example.coursems.security.jwt.JWTProvider;
import com.example.coursems.security.jwt.TokenBlacklistService;
import com.example.coursems.service.UserService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JWTProvider jwtProvider;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private LessonProgressRepository lessonProgressRepository;
    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Value("${jwt-refresh-expire}")
    private Long refreshExpire;

    @Override
    public UserRegisterResponse registerUser(UserRegisterRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username đã tồn tại: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email đã được sử dụng: " + request.getEmail());
        }

        User user = UserMapper.toEntity(request);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        return UserMapper.toRegisterResponse(savedUser);
    }

    @Override
    public JWTResponse loginUser(UserLogin request) {
        // Authenticate - Spring Security sẽ tự kiểm tra user tồn tại + mật khẩu đúng
        // Nếu sai sẽ throw BadCredentialsException, nếu tài khoản bị disable sẽ throw DisabledException
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        // Lấy thông tin user từ DB sau khi authenticate thành công
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
        // Sinh JWT access token
        String token = jwtProvider.generateToken(user.getUsername());
        // Tạo refresh token và lưu vào database
        RefreshToken refreshTokenEntity = RefreshToken.builder()
                .token(token)
                .refreshToken(UUID.randomUUID().toString())
                .username(user.getUsername())
                .expiresAt(Instant.now().plusMillis(refreshExpire))
                .invoked(true)  // true = còn hợp lệ, false = đã thu hồi
                .build();

        refreshTokenRepository.save(refreshTokenEntity);
        log.info("Người dùng {} đăng nhập thành công. Tạo refresh token.", user.getUsername());
        // Build response
        return JWTResponse.builder()
                .token(token)
                .refreshToken(refreshTokenEntity.getRefreshToken())
                .type("Bearer")
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    @Override
    public TokenVerifyResponse verifyToken(String token) {
        // Validate token (sẽ throw JWTException nếu token không hợp lệ hoặc hết hạn)
        if (!jwtProvider.validToken(token)) {
            throw new JWTException("Token không hợp lệ");
        }
        // Lấy username từ token
        String username = jwtProvider.getUsernameFromToken(token);

        // Lấy thông tin user từ database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với username: " + username));
        // Kiểm tra tài khoản còn active không
        if (!user.getIsActive()) {
            throw new JWTException("Tài khoản đã bị vô hiệu hóa");
        }

        // Build response
        return TokenVerifyResponse.builder()
                .valid(true)
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    @Override
    public String refreshToken(String refreshToken) {
        // Tìm refresh token trong database
        RefreshToken refreshTokenEntity = refreshTokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token không tồn tại"));
        // Kiểm tra refresh token đã bị thu hồi chưa
        if (!refreshTokenEntity.getInvoked()) {
            log.warn("Refresh token {} has been revoked", refreshToken);
            // Xóa refresh token khỏi database để bảo mật
            refreshTokenRepository.delete(refreshTokenEntity);
            throw new JWTException("Refresh token đã bị thu hồi");
        }
        // Kiểm tra refresh token đã hết hạn chưa
        if (refreshTokenEntity.getExpiresAt().isBefore(Instant.now())) {
            log.warn("Refresh token {} has expired", refreshToken);
            // Xóa refresh token hết hạn khỏi database
            refreshTokenRepository.delete(refreshTokenEntity);
            throw new JWTException("Refresh token đã hết hạn");
        }
        // Kiểm tra user còn tồn tại và active không
        User user = userRepository.findByUsername(refreshTokenEntity.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        if (!user.getIsActive()) {
            log.warn("Người dùng {} không hoạt động, không thể làm mới token", user.getUsername());
            refreshTokenRepository.delete(refreshTokenEntity);
            throw new JWTException("Tài khoản đã bị vô hiệu hóa");
        }

        // Cấp lại access token mới
        String newAccessToken = jwtProvider.generateToken(refreshTokenEntity.getUsername());
        log.info("Token truy cập mới được tạo cho người dùng {}", refreshTokenEntity.getUsername());

        return newAccessToken;
    }

    @Override
    public UserResponse getCurrentUser(String token) {
        // Validate token (sẽ throw JWTException nếu token không hợp lệ hoặc hết hạn)
        if (!jwtProvider.validToken(token)) {
            throw new JWTException("Token không hợp lệ");
        }
        // Lấy username từ token
        String username = jwtProvider.getUsernameFromToken(token);

        // Lấy thông tin user từ database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với username: " + username));
        // Kiểm tra tài khoản còn active không
        if (!user.getIsActive()) {
            throw new JWTException("Tài khoản đã bị vô hiệu hóa");
        }

        return UserMapper.toUserProfileResponse(user);
    }

    @Override
    public PageResponse<UserResponse> getAllUsers(String role, Boolean isActive, int page, int size) {
        Role roleEnum = null;
        if (role != null && !role.trim().isEmpty()) {
            try {
                roleEnum = Role.valueOf(role.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new ValidationException("role", 
                    "Role không hợp lệ. Chỉ chấp nhận: ADMIN, TEACHER, STUDENT");
            }
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<User> userPage = userRepository.findUsersWithFilters(roleEnum, isActive, pageable);

        List<UserResponse> items = userPage.getContent().stream()
                .map(UserMapper::toUserProfileResponse)
                .toList();

        Pagination pagination = Pagination.builder()
                .currentPage(userPage.getNumber())
                .pageSize(userPage.getSize())
                .totalPages(userPage.getTotalPages())
                .totalItems(userPage.getTotalElements())
                .build();

        return PageResponse.<UserResponse>builder()
                .items(items)
                .pagination(pagination)
                .build();
    }

    @Override
    public PageResponse<UserResponse> getAllUsersByStatus(Boolean isActive, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<User> userPage = userRepository.findUsersWithStatus(isActive, pageable);

        List<UserResponse> items = userPage.getContent().stream()
                .map(UserMapper::toUserProfileResponse)
                .toList();

        Pagination pagination = Pagination.builder()
                .currentPage(userPage.getNumber())
                .pageSize(userPage.getSize())
                .totalPages(userPage.getTotalPages())
                .totalItems(userPage.getTotalElements())
                .build();

        return PageResponse.<UserResponse>builder()
                .items(items)
                .pagination(pagination)
                .build();
    }

    @Override
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));
        return UserMapper.toUserProfileResponse(user);
    }

    @Override
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateResourceException("Username đã tồn tại: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email đã được sử dụng: " + request.getEmail());
        }
        if (request.getRole() == null ||
                (request.getRole() != Role.ADMIN &&
                        request.getRole() != Role.TEACHER &&
                        request.getRole() != Role.STUDENT)) {
            throw new ValidationException("role", "Role phải là ADMIN, TEACHER hoặc STUDENT");
        }

        User user = UserMapper.fromCreateRequest(request);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);
        return UserMapper.toUserProfileResponse(savedUser);
    }

    @Override
    public UserResponse updateUserRole(Long userId, UpdateUserRoleRequest request) {
        // tìm xem người dùng có tồn tại không
        // nếu không tồn tại thì throw ResourceNotFoundException
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Giảng viên với ID: " + userId + " không tồn tại"));
        //check user được update phải admin ko
        if (targetUser.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Không được phép cập nhật vai trò của tài khoản ADMIN");
        }
        targetUser.setRole(request.getRole());
        User updatedUser = userRepository.save(targetUser);

        return UserMapper.toUserProfileResponse(updatedUser);

    }

    @Override
    public UserResponse UpdateUser(Long userId, UpdateUserRequest request) {
        // 1. Tìm user cần update
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng với ID: " + userId + " không tồn tại"));

        // 2. Lấy thông tin người dùng đang đăng nhập
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication.getPrincipal() instanceof UserDetails)) {
            throw new AccessDeniedException("Không được phép cập nhật thông tin người dùng");
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        // 3. Kiểm tra quyền: OWNER hoặc ADMIN
        boolean isOwner = userDetails.getUsername().equals(targetUser.getUsername());
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Không được phép cập nhật thông tin người dùng khác");
        }
        // 4. Kiểm tra email trùng lặp (nếu email thay đổi)
        if (!targetUser.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email đã được sử dụng: " + request.getEmail());
        }

        // 5. Cập nhật thông tin
        targetUser.setFullName(request.getFullName());
        targetUser.setEmail(request.getEmail());
        User updatedUser = userRepository.save(targetUser);
        return UserMapper.toUserProfileResponse(updatedUser);
    }

    @Override
    public UserResponse updateUserStatus(Long userId, UpdateUserStatusRequest request) {
        Boolean isActive = request.getIsActive();
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));
        targetUser.setIsActive(isActive);
        // Lấy username của người dùng đang đăng nhập thực hiện request
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        // Kiểm tra nếu là tài khoản của chính mình và đang thực hiện deactive (isActive = false)
        if (targetUser.getUsername().equals(currentUsername) && Boolean.FALSE.equals(isActive)) {
            throw new BusinessException("Không thể vô hiệu hóa tài khoản của chính bạn");
        }
        if (targetUser.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Không được phép cập nhật vai trò của tài khoản ADMIN");
        }
        User updatedUser = userRepository.save(targetUser);
        return UserMapper.toUserProfileResponse(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        // 1. Không tự xóa chính mình
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        if (targetUser.getUsername().equals(currentUsername)) {
            throw new BusinessException("Không thể tự xóa tài khoản của chính bạn");
        }

        // 2. Không cho xóa tài khoản ADMIN
        if (targetUser.getRole() == Role.ADMIN) {
            throw new AccessDeniedException("Không được phép xóa tài khoản ADMIN");
        }
        // 3. Nếu là TEACHER: Chặn xóa cứng nếu đã có khóa học (Bảo vệ dữ liệu hệ thống)
        if (targetUser.getRole() == Role.TEACHER && courseRepository.existsByTeacher_UserId(userId)) {
            throw new BusinessException("Không thể xóa giáo viên đã có khóa học. Việc này sẽ phá hủy dữ liệu học tập của nhiều học sinh khác.");
        }
        // 4. DỌN DẸP DỮ LIỆU CỦA STUDENT THEO THỨ TỰ TỪ BẢNG CON -> BẢNG CHA
        if (targetUser.getRole() == Role.STUDENT) {

            // Lấy danh sách các lượt đăng ký của học sinh này
            List<Enrollment> enrollments = enrollmentRepository.findByStudent_UserId(userId);

            if (!enrollments.isEmpty()) {
                // 4.1. Phải xóa tiến độ học (LessonProgress) trỏ tới Enrollment trước
                lessonProgressRepository.deleteByEnrollmentIn(enrollments);

                // 4.2. Xong mới xóa được lượt đăng ký (Enrollments)
                enrollmentRepository.deleteAll(enrollments);
            }

            // 4.3. Xóa các đánh giá (Reviews) của học sinh này
            reviewRepository.deleteByStudent_UserId(userId);
        }
        // 5. Dọn dẹp dữ liệu rác chung của user (Notification, RefreshToken)
        notificationRepository.deleteByUser_UserId(userId);
        refreshTokenRepository.deleteByUsername(targetUser.getUsername());
        // 6. Cuối cùng, khi không còn khóa ngoại nào trỏ tới, ta mới xóa User
        userRepository.delete(targetUser);
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Người dùng với ID: " + userId + " không tồn tại"));

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication.getPrincipal() instanceof UserDetails)) {
            throw new AccessDeniedException("Không được phép thực hiện hành động này");
        }
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();

        boolean isOwner = userDetails.getUsername().equals(targetUser.getUsername());
        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("Không được phép đổi mật khẩu của người dùng khác");
        }

        if (targetUser.getRole() == Role.ADMIN && !isOwner) {
            throw new AccessDeniedException("Không được phép đổi mật khẩu của tài khoản ADMIN khác");
        }

        if (isOwner) {
            if (request.getOldPassword() == null || request.getOldPassword().isBlank()) {
                throw new ValidationException("oldPassword", "Vui lòng nhập mật khẩu cũ");
            }
            if (!passwordEncoder.matches(request.getOldPassword(), targetUser.getPasswordHash())) {
                throw new ValidationException("oldPassword", "Mật khẩu cũ không chính xác");
            }
        }

        if (passwordEncoder.matches(request.getNewPassword(), targetUser.getPasswordHash())) {
            throw new ValidationException("newPassword", "Mật khẩu mới không được trùng với mật khẩu cũ");
        }

        targetUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(targetUser);
    }

    @Override
    @Transactional
    public void logoutUser(String accessToken) {
        tokenBlacklistService.blacklistToken(accessToken);
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        refreshTokenRepository.deleteByUsername(username);
        log.info("Người dùng {} đã đăng xuất thành công.", username);
    }


}

