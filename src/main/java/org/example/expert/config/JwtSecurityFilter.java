package org.example.expert.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.expert.domain.common.dto.AuthUser;
import org.example.expert.domain.user.enums.UserRole;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtSecurityFilter extends OncePerRequestFilter {

	private final JwtUtil jwtUtil;

	@Override
	protected void doFilterInternal(
		HttpServletRequest httpRequest,
		HttpServletResponse httpResponse,
		FilterChain chain
	) throws ServletException, IOException {
		String bearerJwt = httpRequest.getHeader("Authorization");

		if (bearerJwt != null && bearerJwt.startsWith("Bearer ")) {
			String jwt = jwtUtil.substringToken(bearerJwt);
			try {
				Claims claims = jwtUtil.extractClaims(jwt);
				if (claims != null && SecurityContextHolder.getContext().getAuthentication() == null) {
					Long userId = Long.parseLong(claims.getSubject());
					String email = claims.get("email", String.class);
					String nickname = claims.get("nickname", String.class);
					UserRole userRole = UserRole.valueOf(claims.get("userRole", String.class));

					AuthUser authUser = new AuthUser(userId, email, nickname, userRole);

					// Spring Security 권한 형식("ROLE_ADMIN", "ROLE_USER")으로 등록
					UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
						authUser,
						null,
						List.of(new SimpleGrantedAuthority("ROLE_" + userRole.name()))
					);
					authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpRequest));
					SecurityContextHolder.getContext().setAuthentication(authenticationToken);
				}
			} catch (SecurityException | MalformedJwtException e) {
				log.error("Invalid JWT signature, 유효하지 않는 JWT 서명 입니다.", e);
				httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "유효하지 않는 JWT 서명입니다.");
				return;
			} catch (ExpiredJwtException e) {
				log.error("Expired JWT token, 만료된 JWT token 입니다.", e);
				httpResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "만료된 JWT 토큰입니다.");
				return;
			} catch (UnsupportedJwtException e) {
				log.error("Unsupported JWT token, 지원되지 않는 JWT 토큰 입니다.", e);
				httpResponse.sendError(HttpServletResponse.SC_BAD_REQUEST, "지원되지 않는 JWT 토큰입니다.");
				return;
			} catch (Exception e) {
				log.error("Internal server error", e);
				httpResponse.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
				return;
			}
		}

		chain.doFilter(httpRequest, httpResponse);
	}
}
