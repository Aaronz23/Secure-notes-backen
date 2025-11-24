package com.secure.notes.security.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.secure.notes.models.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;


//ESTA CLASE FORMA PARTE DE LA LOGICA DE AUTENTICACION DEL USUARIO DEL SISTEMA (SECURITY) Y U FUNCIO ES BRINDAR DETALLES AL USUARIO AUTENTICADO A SPRING SECURITY
//ESTA CLASE ES UNA IMPLEMENTACION DE LA CLASE DE LA INTERFAZ DE "UserDetails"

@NoArgsConstructor
@Data
@Service
public class UserDetailsImpl implements UserDetails {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String userName;
    private String email;

    @JsonIgnore //EVITA QUE SE EXPONGA EN RESPUESTA DE JSON (SON BUENAS PRACTICAS DE SGURIDAD)
    private String password;

    private boolean is2faEnabled;

    private Collection<? extends GrantedAuthority> authorities;


    //ESTE CONSTRUCTOR SE USA PARA CREAR UNA INSTANCIA CON TODA LA INFORMACION DEL USUARIO
    public UserDetailsImpl(Long id, String userName, String email, String password,
                           boolean is2faEnabled, Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.is2faEnabled = is2faEnabled;
        this.authorities = authorities;
    }

    //ESTE ES UN PUENTE ENTRE LA ENTIDAD Y EL SISTEMA DESGURIDAD
    //TOMA UN OBJETO 'User' QUE ES LA ENTIDAD DEL MODELO DE LA BASE DE DATOS
    //CONVIERTE EL ROL DE USUARIO A UN OBJETO "GrantedAuthority"
    //CREA Y DEVUELVE UN OBJETO "UserDetailsImpl" CON TODA LA INFORMACION NECESARIA PARA SPRING BOOT
    public static UserDetailsImpl build(User user) {
        GrantedAuthority authority = new SimpleGrantedAuthority(user.getRole().getRoleName().name());

        return new UserDetailsImpl(
                user.getUserId(),
                user.getUserName(),
                user.getEmail(),
                user.getPassword(),
                user.isTwoFactorEnabled(),
                List.of(authority) // Wrapping the single authority in a list
        );
    }


    //DEVUELVE LOS ROLES O PERMISOS DEL USUARIO
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    //DEVUELVE LA CONTRASEÑA PARA COMPARAR CON LOGIN
    @Override
    public String getPassword() {
        return password;
    }


    //DEVUELVE EL NOMBRE DEL USUARIO
    @Override
    public String getUsername() {
        return userName;
    }

    //SIEMPRE TRUE (LA CUENT NUNCA EXPIRA)
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    //SIEMPRE TRUE (LA CUENTA NO ESTA BLOQUEADA)
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    //SIEMPRE TRUE (LAS CREDENCIALES NUNCA EXPIRAN)
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    //SIEMPRE TRUE (USUARIO HABILITADO)
    @Override
    public boolean isEnabled() {
        return true;
    }


    //PARA VERIFICAR SI TIEN AUTENTICACION POR DOS PASOS
    public boolean is2faEnabled() {
        return is2faEnabled;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }
}
