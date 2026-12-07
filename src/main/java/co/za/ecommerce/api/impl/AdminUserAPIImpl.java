package co.za.ecommerce.api.impl;

import co.za.ecommerce.api.AdminUserAPI;
import co.za.ecommerce.config.AppConstants;
import co.za.ecommerce.dto.api.OrderDTOListApiResource;
import co.za.ecommerce.dto.api.ResetPwdDTOApiResource;
import co.za.ecommerce.dto.api.UserListDTOApiResource;
import co.za.ecommerce.dto.api.UsersListApiResource;
import co.za.ecommerce.dto.order.OrderDTO;
import co.za.ecommerce.model.AccountStatus;

import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static java.time.Instant.now;

/**
 * ADMIN only — administrative user management. Non-admin callers get 403.
 */
@Slf4j
@RestController
@RequestMapping("api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserAPIImpl extends API implements AdminUserAPI {

    @Override
    @GetMapping
    public ResponseEntity<UsersListApiResource> getAllUsers(
            @RequestParam(name = "page", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer page,
            @RequestParam(name = "size", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer size,
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_USERS_BY, required = false) String sortBy,
            @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "status", required = false) String status
    ) {
        log.info("ResponseEntity<UsersListApiResource> getAllUsers(page, size, sortBy, sortOrder, search, status)");
        return ResponseEntity.ok(
                UsersListApiResource.builder()
                        .timestamp(now())
                        .data(userService.getAllUsers(page, size, sortBy, sortOrder, search, status))
                        .message("All users retrieved.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<UserListDTOApiResource> getUserById(@PathVariable ObjectId id) {
        log.info("ResponseEntity<UserListDTOApiResource> getUserById(@PathVariable ObjectId id)");
        return ResponseEntity.ok(
                UserListDTOApiResource.builder()
                        .timestamp(now())
                        .data(userService.getUserById(id))
                        .message("User retrieved.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PatchMapping("/{id}/suspend")
    public ResponseEntity<UserListDTOApiResource> suspendUser(@PathVariable ObjectId id) {
        log.info("ResponseEntity<UserListDTOApiResource> suspendUser(@PathVariable ObjectId id)");
        return ResponseEntity.ok(
                UserListDTOApiResource.builder()
                        .timestamp(now())
                        .data(userService.updateUserStatus(id, AccountStatus.SUSPENDED))
                        .message("User suspended.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PatchMapping("/{id}/unsuspend")
    public ResponseEntity<UserListDTOApiResource> unsuspendUser(@PathVariable ObjectId id) {
        log.info("ResponseEntity<UserListDTOApiResource> unsuspendUser(@PathVariable ObjectId id)");
        return ResponseEntity.ok(
                UserListDTOApiResource.builder()
                        .timestamp(now())
                        .data(userService.updateUserStatus(id, AccountStatus.ACTIVE))
                        .message("User reactivated.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @GetMapping("/{id}/orders")
    public ResponseEntity<OrderDTOListApiResource> getUserOrders(@PathVariable ObjectId id) {
        log.info("ResponseEntity<OrderDTOListApiResource> getUserOrders(@PathVariable ObjectId id)");
        List<OrderDTO> orders = orderService.getUserOrders(id);
        return ResponseEntity.ok(
                OrderDTOListApiResource.builder()
                        .timestamp(now())
                        .data(orders)
                        .message(String.format("Retrieved %d order(s) for user.", orders.size()))
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }

    @Override
    @PostMapping("/{id}/reset-password")
    public ResponseEntity<ResetPwdDTOApiResource> resetPassword(@PathVariable ObjectId id) {
        log.info("ResponseEntity<ResetPwdDTOApiResource> resetPassword(@PathVariable ObjectId id)");
        return ResponseEntity.ok(
                ResetPwdDTOApiResource.builder()
                        .timestamp(now())
                        .data(userService.adminResetPassword(id))
                        .message("Password reset. A temporary password has been emailed to the user.")
                        .status(String.valueOf(HttpStatus.OK))
                        .statusCode(HttpStatus.OK.value())
                        .build()
        );
    }
}
