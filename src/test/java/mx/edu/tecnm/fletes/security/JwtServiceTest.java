package mx.edu.tecnm.fletes.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import mx.edu.tecnm.fletes.usuario.Rol;

class JwtServiceTest {

    private static final String CLAVE_A = "GB9qEFbkhhVSohlzcTB+v0BCG5uH27zasSRrSr3UyEH34Ijx1QpVExPNSXl/fVP5";
    private static final String CLAVE_B = "dGVzdC1jbGF2ZS1kaXN0aW50YS1wYXJhLXZlcmlmaWNhci1maXJtYS0xMjM0NTY3OA==";

    private final JwtService jwtService = new JwtService(new JwtProperties(CLAVE_A, 60));

    @Test
    void tokenValidoDevuelveElEmail() {
        String token = jwtService.generarToken("despacho@ufletsa.com.mx", Rol.DISPATCHER);

        assertThat(jwtService.extraerEmail(token)).contains("despacho@ufletsa.com.mx");
    }

    @Test
    void tokenFirmadoConOtraClaveNoEsValido() {
        String token = new JwtService(new JwtProperties(CLAVE_B, 60)).generarToken("x@ufletsa.com.mx", Rol.ADMIN);

        assertThat(jwtService.extraerEmail(token)).isEmpty();
    }

    @Test
    void tokenExpiradoNoEsValido() {
        String token = new JwtService(new JwtProperties(CLAVE_A, -1)).generarToken("x@ufletsa.com.mx", Rol.ADMIN);

        assertThat(jwtService.extraerEmail(token)).isEmpty();
    }

    @Test
    void textoQueNoEsTokenNoEsValido() {
        assertThat(jwtService.extraerEmail("no-es-un-jwt")).isEmpty();
    }
}
