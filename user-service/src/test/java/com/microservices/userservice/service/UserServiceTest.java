package com.microservices.userservice.service;

import com.microservices.userservice.client.ProductClient;
import com.microservices.userservice.dto.request.CreateUserRequest;
import com.microservices.userservice.dto.request.UpdateUserRequest;
import com.microservices.userservice.dto.response.ProductResponse;
import com.microservices.userservice.dto.response.UserDetailResponse;
import com.microservices.userservice.dto.response.UserResponse;
import com.microservices.userservice.entity.User;
import com.microservices.userservice.entity.UserProduct;
import com.microservices.userservice.exception.DuplicateDataException;
import com.microservices.userservice.exception.NotFoundException;
import com.microservices.userservice.kafka.producer.UserKafkaProducer;
import com.microservices.userservice.repository.UserActivityRepository;
import com.microservices.userservice.repository.UserProductRepository;
import com.microservices.userservice.repository.UserRepository;
import com.microservices.userservice.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private UserProductRepository userProductRepository;
    @Mock private UserActivityRepository userActivityRepository;
    @Mock private ProductClient productClient;
    @Mock private UserKafkaProducer kafkaProducer;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;
    private ProductResponse sampleProduct;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .ktpNumber("3173170000000001")
                .fullName("Budi Santoso")
                .email("budi@mail.com")
                .phoneNumber("081234567890")
                .age(30)
                .address("Jakarta")
                .build();

        sampleProduct = ProductResponse.builder()
                .id(1L)
                .productCode("PRD001")
                .productName("Laptop Gaming")
                .description("Gaming laptop")
                .price(15_000_000.0)
                .build();
    }

    // ─────────────────────────────────────────────────────────────────────
    // CREATE USER
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("createUser – success")
    void createUser_success() {
        CreateUserRequest request = new CreateUserRequest();
        request.setKtpNumber("3173170000000001");
        request.setFullName("Budi Santoso");
        request.setEmail("budi@mail.com");
        request.setPhoneNumber("081234567890");
        request.setAge(30);
        request.setAddress("Jakarta");
        request.setProductIds(List.of(1L));

        when(userRepository.existsByKtpNumber("3173170000000001")).thenReturn(false);
        when(productClient.getProductsById(List.of(1L))).thenReturn(List.of(sampleProduct));
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(userProductRepository.saveAll(anyList())).thenReturn(List.of());

        UserResponse result = userService.createUser(request);

        assertThat(result).isNotNull();
        assertThat(result.getKtpNumber()).isEqualTo("3173170000000001");
        verify(kafkaProducer).send(eq("3173170000000001"), any());
    }

    @Test
    @DisplayName("createUser – duplicate KTP throws DuplicateDataException")
    void createUser_duplicateKtp_throwsException() {
        CreateUserRequest request = new CreateUserRequest();
        request.setKtpNumber("3173170000000001");
        request.setProductIds(List.of(1L));

        when(userRepository.existsByKtpNumber("3173170000000001")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateDataException.class)
                .hasMessageContaining("KTP number already exists");

        verify(userRepository, never()).save(any());
        verify(kafkaProducer, never()).send(any(), any());
    }

    @Test
    @DisplayName("createUser – no valid products throws NotFoundException")
    void createUser_noValidProducts_throwsException() {
        CreateUserRequest request = new CreateUserRequest();
        request.setKtpNumber("3173170000000001");
        request.setProductIds(List.of(99L));

        when(userRepository.existsByKtpNumber("3173170000000001")).thenReturn(false);
        when(productClient.getProductsById(List.of(99L))).thenReturn(List.of());

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(NotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    // ─────────────────────────────────────────────────────────────────────
    // GET USER DETAIL
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getUser – returns enriched detail")
    void getUser_returnsEnrichedDetail() {
        UserProduct up = UserProduct.builder().userId(1L).productId(1L).productName("Laptop Gaming").build();

        when(userRepository.findByKtpNumber("3173170000000001")).thenReturn(Optional.of(sampleUser));
        when(userProductRepository.findByUserId(1L)).thenReturn(List.of(up));
        when(productClient.getProductsById(List.of(1L))).thenReturn(List.of(sampleProduct));

        UserDetailResponse result = userService.getUser("3173170000000001");

        assertThat(result.getKtpNumber()).isEqualTo("3173170000000001");
        assertThat(result.getProducts()).hasSize(1);
        assertThat(result.getProducts().get(0).getProductName()).isEqualTo("Laptop Gaming");
    }

    @Test
    @DisplayName("getUser – not found throws NotFoundException")
    void getUser_notFound_throwsException() {
        when(userRepository.findByKtpNumber("9999999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser("9999999999999999"))
                .isInstanceOf(NotFoundException.class);
    }

    // ─────────────────────────────────────────────────────────────────────
    // UPDATE USER
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateUser – success replaces products and publishes event")
    void updateUser_success() {
        UpdateUserRequest request = new UpdateUserRequest();
        request.setFullName("Budi Updated");
        request.setEmail("budi.new@mail.com");
        request.setPhoneNumber("081234567890");
        request.setAge(31);
        request.setAddress("Bandung");
        request.setProductIds(List.of(1L));

        when(userRepository.findByKtpNumber("3173170000000001")).thenReturn(Optional.of(sampleUser));
        when(productClient.getProductsById(List.of(1L))).thenReturn(List.of(sampleProduct));
        when(userProductRepository.findByUserId(1L)).thenReturn(List.of());
        when(userRepository.save(any(User.class))).thenReturn(sampleUser);
        when(userProductRepository.saveAll(anyList())).thenReturn(List.of());

        UserResponse result = userService.updateUser("3173170000000001", request);

        assertThat(result).isNotNull();
        verify(kafkaProducer).send(eq("3173170000000001"), any());
    }

    // ─────────────────────────────────────────────────────────────────────
    // DELETE USER
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteUser – success removes user and publishes event")
    void deleteUser_success() {
        when(userRepository.findByKtpNumber("3173170000000001")).thenReturn(Optional.of(sampleUser));
        when(userProductRepository.findByUserId(1L)).thenReturn(List.of());

        userService.deleteUser("3173170000000001");

        verify(userRepository).delete(sampleUser);
        verify(kafkaProducer).send(eq("3173170000000001"), any());
    }

    @Test
    @DisplayName("deleteUser – not found throws NotFoundException")
    void deleteUser_notFound_throwsException() {
        when(userRepository.findByKtpNumber("9999999999999999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser("9999999999999999"))
                .isInstanceOf(NotFoundException.class);

        verify(userRepository, never()).delete(any());
    }

    // ─────────────────────────────────────────────────────────────────────
    // INTERNAL – deleteUserProductRelations
    // ─────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteUserProductRelations – delegates to repository")
    void deleteUserProductRelations_success() {
        userService.deleteUserProductRelations(1L);
        verify(userProductRepository).deleteByProductId(1L);
    }
}
