package me.dev.springbookstore.orders;


import me.dev.springbookstore.books.BookEntity;
import me.dev.springbookstore.books.BookStatus;
import me.dev.springbookstore.books.BookStoreRepository;
import me.dev.springbookstore.orders.dto.OrderCreateRequest;
import me.dev.springbookstore.orders.dto.OrderItemCreateRequest;
import me.dev.springbookstore.orders.dto.OrderResponse;
import me.dev.springbookstore.orders.entity.OrderEntity;
import me.dev.springbookstore.users.UserEntity;
import me.dev.springbookstore.users.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository orderRepository;
    @Mock
    BookStoreRepository bookStoreRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    private OrderMapper orderMapper;
    @InjectMocks
    OrderService orderService;

    @BeforeEach
    void setUpCurrentUser() {
        UserDetails userDetails = User
                .withUsername("user")
                .password("password")
                .roles("USER")
                .build();
        var authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUsername("user");
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(user));

    }

    @AfterEach
    void clearSecurity() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldCreateOrderSuccessfully() {
        var request = new OrderCreateRequest(
                List.of(new OrderItemCreateRequest(1L, 2))
        );

        BookEntity book = new BookEntity();
        book.setId(1L);
        book.setTitle("Book 1");
        book.setAmount(12);
        book.setPrice(10L);
        book.setBookStatus(BookStatus.IN_STOCK);

        when(bookStoreRepository.findById(1L)).thenReturn(Optional.of(book));

        OrderResponse response = mock(OrderResponse.class);

        when(orderRepository.save(any(OrderEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(orderMapper.toResponse(any(OrderEntity.class)))
                .thenReturn(response);


        OrderResponse result = orderService.createOrder(request);


        ArgumentCaptor<OrderEntity> captor = ArgumentCaptor.forClass(OrderEntity.class);
        verify(orderRepository).save(captor.capture());
        OrderEntity order = captor.getValue();


        assertThat(result).isEqualTo(response);
        assertThat(order.getTotalPrice()).isEqualTo(20);
        assertThat(book.getAmount()).isEqualTo(10);
        verify(orderRepository).save(any(OrderEntity.class));

    }
}
