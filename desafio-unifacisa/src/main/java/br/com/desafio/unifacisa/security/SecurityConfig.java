package br.com.desafio.unifacisa.security;

import br.com.desafio.unifacisa.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final RespostaErroAutenticacao respostaErroAutenticacao;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter(jwtService, usuarioRepository, respostaErroAutenticacao);
    }

    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/v1/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
                        .requestMatchers("/api/v1/usuarios", "/api/v1/usuarios/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/professores", "/api/v1/professores/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/aluno/me").hasRole("ALUNO")
                        .requestMatchers("/api/v1/meu-grupo", "/api/v1/meu-grupo/**").hasRole("ALUNO")
                        .requestMatchers("/api/v1/professor/**").hasRole("PROFESSOR")
                        .requestMatchers("/api/v1/turmas/*/alunos", "/api/v1/turmas/*/alunos/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/turmas", "/api/v1/turmas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/grupos/*/integrantes").hasAnyRole("ADMIN", "PROFESSOR", "ALUNO")
                        .requestMatchers(HttpMethod.POST, "/api/v1/grupos/*/integrantes").hasAnyRole("ADMIN", "ALUNO")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/grupos/*/integrantes/*").hasAnyRole("ADMIN", "ALUNO")
                        .requestMatchers(HttpMethod.GET, "/api/v1/grupos/*/projeto", "/api/v1/grupos/*/projeto/arquivo")
                            .hasAnyRole("ADMIN", "PROFESSOR", "ALUNO")
                        .requestMatchers(HttpMethod.POST, "/api/v1/grupos/*/projeto", "/api/v1/grupos/*/projeto/arquivo")
                            .hasAnyRole("ADMIN", "ALUNO")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/grupos/*/projeto").hasAnyRole("ADMIN", "ALUNO")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/grupos/*/projeto/arquivo").hasAnyRole("ADMIN", "ALUNO")
                        .requestMatchers("/api/v1/grupos/*/avaliadores", "/api/v1/grupos/*/avaliadores/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/grupos/*/avaliacoes").hasAnyRole("ADMIN", "PROFESSOR", "ALUNO")
                .requestMatchers(HttpMethod.POST, "/api/v1/grupos/*/avaliacoes").hasRole("PROFESSOR")
                .requestMatchers(HttpMethod.PUT, "/api/v1/avaliacoes/*").hasRole("PROFESSOR")
                .requestMatchers(HttpMethod.GET, "/api/v1/grupos/*").hasAnyRole("ADMIN", "PROFESSOR")
                .requestMatchers("/api/v1/grupos", "/api/v1/grupos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/alunos/*").hasAnyRole("ADMIN", "ALUNO")
                        .requestMatchers("/api/v1/alunos", "/api/v1/alunos/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (!response.isCommitted()) {
                                respostaErroAutenticacao.escrever(
                                        request,
                                        response,
                                        HttpStatus.UNAUTHORIZED,
                                        "AUTH_INVALIDA",
                                        "Usuário não autenticado."
                                );
                            }
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            if (!response.isCommitted()) {
                                respostaErroAutenticacao.escrever(
                                        request,
                                        response,
                                        HttpStatus.FORBIDDEN,
                                        "ACESSO_NEGADO",
                                        "Acesso negado."
                                );
                            }
                        }))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
