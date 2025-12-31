package com.campuslink.service

import com.campuslink.model.Personne
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

class UserDetailsImpl(
    val id: Long,
    private val email: String,
    private val password: String,
    private val authorities: Collection<GrantedAuthority>
) : UserDetails {

    companion object {
        fun build(personne: Personne): UserDetailsImpl {
            val authorities = listOf(SimpleGrantedAuthority("ROLE_${personne.role.name}"))
            return UserDetailsImpl(
                personne.idPersonne!!,
                personne.email,
                personne.password,
                authorities
            )
        }
    }

    override fun getAuthorities() = authorities
    override fun getPassword() = password
    override fun getUsername() = email
    override fun isAccountNonExpired() = true
    override fun isAccountNonLocked() = true
    override fun isCredentialsNonExpired() = true
    override fun isEnabled() = true
}
