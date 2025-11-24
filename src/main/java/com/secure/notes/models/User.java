package com.secure.notes.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

//Entidad de usuario, representa a un usiario registrado en el sistema
@Entity //MAPEARA LOS DATOS A UNA TABLA EN LA BASE DE DATOS
@Data //GENERA AUTOMATICAMENTE GETTERS, SETTERS, TOSTRING, HASHCODE Y EQUALS
@NoArgsConstructor //GENERA UN CONSTRUCTOR SIN ARGUMENTOS
@Table(name = "users", uniqueConstraints = { @UniqueConstraint(columnNames = "username"), @UniqueConstraint(columnNames = "email")})
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) //INDICA QUE ID SERA DE MANERA AUTOINCREMENT EN LA BD
    @Column(name = "user_id")
    private Long userId;

    //@NotBlank //NO PUEDE ESTAR EN BLANCO ESTE CAMPO
    @Size(max = 50) //NUMERO DE CARACTERES QUE PUEDE GUARDAR
    @Email
    @Column(name = "email")
    private String email;

    @Size(max = 120) //NUMERO DE CARACTERES QUE PUEDE GUARDAR
    @Column(name = "password")
    @JsonIgnore //EVITA QUE SE EXPONGA EN RESPUESTA DE JSON (SON BUENAS PRACTICAS DE SGURIDAD)
    private String password;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE}) //RELACION DE MUCHOS-A-UNO
    @JoinColumn(name = "role_id", referencedColumnName = "role_id")
    @JsonBackReference //EVITA BUCLES INFINITOS EN SERIALIZACION JSON(CUANDO UN ROL TIENE UNA LISTA DE USUARIOS)
    @ToString.Exclude //EVITA QUE SE MUESTRE EN "toString()" PARA EVITAR RECURSION INFINITA
    private Role role;

    @CreationTimestamp //SE GENERA AUTOMATICAMENTE CUANDO SE CREAR EL REGISTRO
    @Column(updatable = false)
    private LocalDateTime createdDate;

    @UpdateTimestamp //SE ACTUALIZA CADA QUE SE HACE UN UPDATE
    private LocalDateTime updatedDate;

    @NotBlank //NO PUEDE ESTAR EN BLANCO ESTE CAMPO
    @Size(max = 20)
    @Column(name = "username")
    private String userName;


    @Column(name = "totp_secret")
    private String totpSecret;



    //MANEJA ESTADOS DE LA CUENTA DEL USUARIO, SI ESTA BLOQUEADO, SI YA EXPIRO, SI LAS CREDENCIALES EXPIRARON, SI LA VUENTA ESTA HABILITADA
    private boolean accountNonLocked = true;
    private boolean accountNonExpired = true;
    private boolean credentialsNonExpired = true;
    private boolean enabled = true;

    //FECHAS DE EXPIRACION
    private LocalDate credentialsExpiryDate;
    private LocalDate accountExpiryDate;

    //GUARDA EL SECRETO (TOKEN BASE32 FORMA DE COMO ESTA CODIFICADO) PARA USAR APPS COMO GOOGLE AUTHENTICADOR
    private String twoFactorSecret;
    private boolean isTwoFactorEnabled = false;

    //GUARDA COMO SE REGISTRO EL USUARIO SI POR MEDIO DE FORM, GOOGLE O GITHUB
    private String signUpMethod;



    //CREA UN OBJETO "USER" Y ASIGNA DIRECTAMENTE LOS TRES ATRIBUTOS QUE NECESITA EL USUARIO
    public User(String userName, String email, String password) {
        this.userName = userName;
        this.email = email;
        this.password = password;
    }

    //INICIALIZA EL OBJETO "USER" SIN NECESIDAD DE PROPORCIONAR UNA CONTRASEÑA
    public User(String userName, String email) {
        this.userName = userName;
        this.email = email;
    }

    @Override //INDICA QUE UN METODO SE ESTA SOBREESCRIBIENDO EN METODO DE SU CLASE PADRE(SUPERCLASE) O DE UNA INTERFAZ QUE IMPLEMENTA
    public boolean equals(Object o) {
        if (this == o) return true; //COMPARA SI ES EL MISMO OBJETO EN MEMORIA
        if (!(o instanceof User)) return false; //VERIFICA QUE EL OBJETO SEA DE LA CLASE USER
        return userId != null && userId.equals(((User) o).getUserId()); //COMPARA POR ID
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }


}
