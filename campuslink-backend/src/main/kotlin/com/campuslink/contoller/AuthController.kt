package com.campuslink.contoller

import com.campuslink.dto.AuthResponse
import com.campuslink.dto.LoginRequest
import com.campuslink.dto.SignupRequest
import com.campuslink.service.AuthService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.security.crypto.password.PasswordEncoder

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = ["*"])
class AuthController(private val authService: AuthService,
                     private val passwordEncoder: PasswordEncoder) {

    @PostMapping("/login")
    fun login(@RequestBody loginRequest: LoginRequest): ResponseEntity<AuthResponse> {
        return ResponseEntity.ok(authService.login(loginRequest))
    }

    @PostMapping("/signup")
    fun signup(@RequestBody signupRequest: SignupRequest): ResponseEntity<String> {
        return ResponseEntity.ok(authService.signup(signupRequest))
    }
    @GetMapping("/generate-hash")
    fun generateHash(@RequestParam password: String): ResponseEntity<String> {
        val hash = passwordEncoder.encode(password)
        return ResponseEntity.ok("Hash pour '$password': $hash")
    }
}