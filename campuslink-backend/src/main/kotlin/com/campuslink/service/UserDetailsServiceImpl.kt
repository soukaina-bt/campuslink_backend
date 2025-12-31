package com.campuslink.service

import com.campuslink.repository.PersonneRepository
import com.campuslink.service.UserDetailsImpl
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.stereotype.Service

@Service
class UserDetailsServiceImpl(
    private val personneRepository: PersonneRepository
) : UserDetailsService {

    override fun loadUserByUsername(username: String): UserDetails {
        val personne = personneRepository.findByEmail(username)
            .orElseThrow { UsernameNotFoundException("User not found: $username") }
        return UserDetailsImpl.build(personne)
    }
}
