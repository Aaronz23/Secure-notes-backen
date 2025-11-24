package com.secure.notes.security;

import com.secure.notes.config.OAuth2LoginSuccessHandler;
import com.secure.notes.models.Enum.AppRole;
import com.secure.notes.models.Role;
import com.secure.notes.models.User;
import com.secure.notes.repositories.RoleRepository;
import com.secure.notes.repositories.UserRepository;
import com.secure.notes.security.jwt.AuthEntryPointJwt;
import com.secure.notes.security.jwt.AuthTokenFilter;
import com.secure.notes.security.jwt.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;

import java.time.LocalDate;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration //DECLARA QUE ES UN BEAN DE CONFIGURACION PARA SPRING
@EnableWebSecurity //ACTIVA SPRING SECURITY Y PERMITE PERSONALIZAR LA SEGURIDAD WEB

//ACTIVA LA SEGURIDAD A NIVEL DE METODOS
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {

    //ES EL MANEJADOR PERSONALIZADOR QUE RESPONDE CON UN JSON CUANDO UNA PERSONA NO AUTENTICADA INTENTA ACCEDER
    @Autowired //INYECTA LAS DEPENDENCIAS EN ESTE CASO LA CLASE
    private AuthEntryPointJwt unauthorizedHandler;



    @Bean //ES PARA DEFINIR UN OBJETO QUE SERA ADMINISTRADO POR EL FRAMEWORK
    //ESTE ES UN FILTRO PERSONALIZADO PARA LEER JWT DE CADA PETICION, VERIFICARLO Y CARGAR EL USUARIO AUTENTICADO EN EL CONTEXTO DE LA SEGURIDAD
    public AuthTokenFilter authTokenFilter() {
        return new AuthTokenFilter();
    }

    @Autowired //INYECTA LAS DEPENDENCIAS EN ESTE CASO LA CLASE
    @Lazy //FUNCONA PARA HACER UN RETRASO PUEDE SER UN DATO, SI NO ES NECESARIO HACE QUE LO RETRASE PARA CUANDO LO NECESITE SE ACTIVE
    OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;


    @Autowired
    private JwtUtils jwtUtils;

    @Bean //ES PARA DEFINIR UN OBJETO QUE SERA ADMINISTRADO POR EL FRAMEWORK
    //METODO DEFINE TODA LA LOGICA DE SEGURIDAD HTTP
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {

        /*
         PROTECCION CONTRA CSRF(CROSS SITE REQUEST FORGERY)
         ACTIVA PROTECCION CSRF USANDO COOKIES
         PERMITE EXCEPCIONES PARA CIERTAS RUTAS PUBLICAS
         ES UTIL EN SPAS (COMO REACT) PARA ENVIAR AUTOMATICAMENTE EL TOKEN DESDE EL FRONTEND
         */
        http.csrf(csrf ->
                csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .ignoringRequestMatchers("/api/auth/public/**")
        );
        //http.csrf(AbstractHttpConfigurer::disable);

        // REGLAS DE AUTORIZACION
        http.authorizeHttpRequests((requests)
                        -> requests
                        .requestMatchers("/api/admin/**").hasRole("ADMIN") //SOLO ES ACCESIBLE PARA USUARIOS CON ROL DE ADMIN
                        .requestMatchers("/api/csrf-token").permitAll() //NO REQUIEREN AUTENTICACION
                        .requestMatchers("/api/auth/public/**").permitAll() //NO REQUIEREN AUTENTICACION
                        .requestMatchers("/oauth2/**").permitAll() //PERMITE EL FLUJO DE OAuth2 QUE ES UNA AUTENTICACION
                        .anyRequest().authenticated()) //CUALQUIER OTRA RUTA REQUIERE ESTAR AUTENTICADO

                //CONFIGURA LOGIN CON GOOGLE, GITHUB ETC Y CUANDO ES EXITOSO EJECUTA LA LOGICA DE "oAuth2LoginSuccessHandler"
                .oauth2Login(oauth2 -> {
                    oauth2.successHandler(oAuth2LoginSuccessHandler);
                });

        //CUANDO EL USUARIO NO ESTA AUTENTICADO USA UN JSON PARA RESPONDER UN "401 Unauthorized"
        http.exceptionHandling(exception
                -> exception.authenticationEntryPoint(unauthorizedHandler));


        //AGREGA EL FILTRO DE "AuthTokenFilter" ANTES DEL FILTRO ESTANDER DE SPRING PARA LOGIN DE USUARIO "username", "password"
        // ASI EL JWT SE PROCESA ANTES QUE CUALQUIER OTRO INTENTO DE LOGIN
        http.addFilterBefore(authTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);

        //PERMITE AUTENTICACION TRADICIONAL BASADA EN FORMULARIO HTML
        http.formLogin(withDefaults());

        //PERMITE AUTENTICACION BASICA POR ENCABEZADOS HTTP(UTIL PARA PRUEBAS O HERRAMIENTAS COMO POSTMAN)
        http.httpBasic(withDefaults());
        return http.build();
    }


    //ESTE METODO VALIDA LAS CREDENCIALES CUANDO SE HACE LOGIN
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }


    //ES UN CODIFICADOR DE CONTRASEÑAS Y USA EL ALGORITMO BCRYPT QUE ES SEGURO Y NO EXPONE LA CONTRASEÑA
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    //ESTE BLOQUE DE CODIGO ES PARA INICIALIZAR DATPS AL ARRANCAR LA APLIACION
    //CREA LOS ROLES SI NO EXISTEN
    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository,
                                      UserRepository userRepository,
                                      PasswordEncoder passwordEncoder) {
        return args -> {
            Role userRole = roleRepository.findByRoleName(AppRole.ROLE_USER)
                    .orElseGet(() -> roleRepository.save(new Role(AppRole.ROLE_USER)));

            Role adminRole = roleRepository.findByRoleName(AppRole.ROLE_ADMIN)
                    .orElseGet(() -> roleRepository.save(new Role(AppRole.ROLE_ADMIN)));

            if (!userRepository.existsByUserName("user1")) {
                User user1 = new User("user1", "user1@example.com",
                        passwordEncoder.encode("password1"));
                user1.setAccountNonLocked(false);
                user1.setAccountNonExpired(true);
                user1.setCredentialsNonExpired(true);
                user1.setEnabled(true);
                user1.setCredentialsExpiryDate(LocalDate.now().plusYears(1));
                user1.setAccountExpiryDate(LocalDate.now().plusYears(1));
                user1.setTwoFactorEnabled(false);
                user1.setSignUpMethod("email");
                user1.setRole(userRole);
                userRepository.save(user1);
            }

            if (!userRepository.existsByUserName("admin")) {
                User admin = new User("admin", "admin@example.com",
                        passwordEncoder.encode("adminPass"));
                admin.setAccountNonLocked(true);
                admin.setAccountNonExpired(true);
                admin.setCredentialsNonExpired(true);
                admin.setEnabled(true);
                admin.setCredentialsExpiryDate(LocalDate.now().plusYears(1));
                admin.setAccountExpiryDate(LocalDate.now().plusYears(1));
                admin.setTwoFactorEnabled(false);
                admin.setSignUpMethod("email");
                admin.setRole(adminRole);
                userRepository.save(admin);
            }
        };
    }
}
