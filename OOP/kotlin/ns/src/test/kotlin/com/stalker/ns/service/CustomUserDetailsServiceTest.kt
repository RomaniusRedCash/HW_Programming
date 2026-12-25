package com.stalker.ns.service

import com.stalker.ns.entity.User
import com.stalker.ns.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.security.core.userdetails.UsernameNotFoundException

@ExtendWith(MockitoExtension::class)
class CustomUserDetailsServiceTest {

    @Mock
    lateinit var userRepository: UserRepository

    @InjectMocks
    lateinit var userDetailsService: CustomUserDetailsService

    private lateinit var testUser: User

    @BeforeEach
    fun setUp() {
        testUser = User(
            id = 1,
            email = "admin@stalker.com",
            password = "encodedPassword",
            firstName = "Администратор",
            lastName = "Системы"
        )
    }
    @Test
    fun `loadUserByUsername when user exists should return UserDetails with ROLE_USER`() {
        whenever(userRepository.findByEmail("admin@stalker.com")).thenReturn(testUser)
        val userDetails = userDetailsService.loadUserByUsername("admin@stalker.com")
        assertEquals("admin@stalker.com", userDetails.username)
        assertEquals("encodedPassword", userDetails.password)
        assertTrue(userDetails.authorities.any { it.authority == "ROLE_USER" })
        verify(userRepository).findByEmail("admin@stalker.com")
    }

    @Test
    fun `loadUserByUsername when user not exists should throw`() {
        whenever(userRepository.findByEmail("unknown@stalker.com")).thenReturn(null)
        assertThrows<UsernameNotFoundException> {
            userDetailsService.loadUserByUsername("unknown@stalker.com")
        }
    }
}
