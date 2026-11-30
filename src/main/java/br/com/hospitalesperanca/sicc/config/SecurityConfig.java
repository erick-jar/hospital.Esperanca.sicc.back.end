package br.com.hospitalesperanca.sicc.config;

import br.com.hospitalesperanca.sicc.exception.ErroResponse;
import br.com.hospitalesperanca.sicc.repository.UsuarioRepository;
import br.com.hospitalesperanca.sicc.security.JwtAuthFilter;
import br.com.hospitalesperanca.sicc.security.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.io.IOException;
import java.util.List;

/**
 * Regras de acesso da API - espelham o que o front end já faz:
 *  - authGuard  -> toda rota (menos o login) exige usuário autenticado;
 *  - adminGuard -> Configurações/Usuários só para Administrador;
 *  - RH         -> Gerencia Colaboradores, Setores e Funções; consulta os dados de Segurança;
 *  - TST        -> Gerencia EPIs, Movimentações, Estoque e Treinamentos; consulta Pessoas e Funções.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ADMIN = "ADMINISTRADOR";
    private static final String RH = "RH";
    private static final String TECNICO = "TECNICO_SEGURANCA";

    @Bean
    public SecurityFilterChain filtrosDeSeguranca(HttpSecurity http,
                                                  JwtService jwtService,
                                                  UsuarioRepository usuarioRepository,
                                                  ObjectMapper objectMapper) throws Exception {
        http
                // API sem sessão/cookie: a identificação vem do token em cada requisição, por isso CSRF não se aplica
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(sessao -> sessao.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(regras -> regras
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers("/error").permitAll()

                        // 1. Administração de Usuários: exclusivo do Administrador
                        .requestMatchers("/api/usuarios/**").hasRole(ADMIN)

                        // Configurações globais são consultáveis pelos perfis; somente Admin pode alterá-las
                        .requestMatchers(HttpMethod.GET, "/api/configuracoes", "/api/configuracoes/**")
                        .hasAnyRole(ADMIN, RH, TECNICO)
                        .requestMatchers("/api/configuracoes", "/api/configuracoes/**").hasRole(ADMIN)

                        // Todos os perfis podem consultar cadastros e histórico operacional.
                        .requestMatchers(HttpMethod.GET,
                                "/api/colaboradores/**",
                                "/api/setores/**",
                                "/api/funcoes/**",
                                "/api/epis/**",
                                "/api/movimentacoes/**",
                                "/api/treinamentos/**",
                                "/api/solicitacoes-epi/**",
                                "/api/relatorios/**")
                        .hasAnyRole(ADMIN, RH, TECNICO)

                        // O estoque é de acesso exclusivo da Administração e do TST.
                        .requestMatchers(HttpMethod.GET, "/api/estoque", "/api/estoque/**")
                        .hasAnyRole(ADMIN, TECNICO)

                        // RH e Administrador gerenciam os registros de Pessoas e Funções.
                        .requestMatchers(
                                "/api/colaboradores/**",
                                "/api/setores/**",
                                "/api/funcoes/**")
                        .hasAnyRole(ADMIN, RH)

                        // TST e Administrador gerenciam os registros de Segurança.
                        .requestMatchers(
                                "/api/epis/**",
                                "/api/movimentacoes/**",
                                "/api/estoque",
                                "/api/estoque/**",
                                "/api/treinamentos/**")
                        .hasAnyRole(ADMIN, TECNICO)

                        // 4. Relatórios consolidados (Dashboard e abas de relatório)
                        .requestMatchers(HttpMethod.GET, "/api/relatorios/**")
                        .hasAnyRole(ADMIN, RH, TECNICO)

                        // Etapas da solicitação: aprovação TST, entrega RH e recusa validada por etapa.
                        .requestMatchers(HttpMethod.POST, "/api/solicitacoes-epi")
                        .hasAnyRole(ADMIN, RH, TECNICO)
                        .requestMatchers(HttpMethod.PATCH, "/api/solicitacoes-epi/*/aprovar-tecnica")
                        .hasAnyRole(ADMIN, TECNICO)
                        .requestMatchers(HttpMethod.PATCH, "/api/solicitacoes-epi/*/entregar")
                        .hasAnyRole(ADMIN, RH)
                        .requestMatchers(HttpMethod.PATCH, "/api/solicitacoes-epi/*/rejeitar")
                        .hasAnyRole(ADMIN, RH, TECNICO)

                        .requestMatchers(HttpMethod.GET, "/api/auth/me").authenticated()
                        .anyRequest().hasRole(ADMIN))
                .exceptionHandling(erros -> erros
                        // sem token ou token inválido/expirado
                        .authenticationEntryPoint((request, response, ex) -> escreverErro(response, objectMapper,
                                HttpStatus.UNAUTHORIZED, "Acesso negado. Faça login para continuar."))
                        // logado, mas o perfil não tem permissão
                        .accessDeniedHandler((request, response, ex) -> escreverErro(response, objectMapper,
                                HttpStatus.FORBIDDEN, "Seu perfil não tem permissão para acessar este recurso.")))
                .addFilterBefore(new JwtAuthFilter(jwtService, usuarioRepository),
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /** BCrypt: a senha é gravada como um hash com "sal" e não pode ser revertida. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** Libera o front end Angular (outra porta/origem) para chamar a API. */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(@Value("${sicc.cors.origens}") List<String> origens) {
        CorsConfiguration configuracao = new CorsConfiguration();
        configuracao.setAllowedOrigins(origens);
        configuracao.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracao.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        UrlBasedCorsConfigurationSource fonte = new UrlBasedCorsConfigurationSource();
        fonte.registerCorsConfiguration("/**", configuracao);
        return fonte;
    }

    private static void escreverErro(HttpServletResponse response, ObjectMapper objectMapper,
                                     HttpStatus status, String mensagem) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json;charset=UTF-8");
        objectMapper.writeValue(response.getWriter(), ErroResponse.de(status, mensagem));
    }
}
