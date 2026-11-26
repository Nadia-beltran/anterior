package ar.edu.turnos.infrastructure.web.auth;

import ar.edu.turnos.application.auth.AccessTokens;
import ar.edu.turnos.application.auth.StaffAccounts;
import ar.edu.turnos.application.exception.UnauthenticatedException;
import ar.edu.turnos.application.port.AuthenticatedStaff;
import ar.edu.turnos.infrastructure.web.StaffPrincipal;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

public class JwtStaffAuthentication implements AccessTokens, Converter<Jwt, AbstractAuthenticationToken> {
    static final String ISSUER = "turnos-odontologia";
    static final String ACCESS_TYPE = "access";

    private final JwtEncoder encoder;
    private final StaffAccounts accounts;
    private final Clock clock;

    public JwtStaffAuthentication(JwtEncoder encoder, StaffAccounts accounts, Clock clock) {
        this.encoder = encoder;
        this.accounts = accounts;
        this.clock = clock;
    }

    @Override
    public String issue(AuthenticatedStaff staff) {
        var now = clock.instant();
        var claims = JwtClaimsSet.builder().issuer(ISSUER).subject(staff.userId().toString())
                .issuedAt(now).expiresAt(now.plusSeconds(LIFETIME_SECONDS))
                .claim("token_use", ACCESS_TYPE).claim("role", staff.role().name())
                .claim("clinic_id", staff.clinicId().toString()).build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        try {
            var staff = accounts.current(UUID.fromString(jwt.getSubject()));
            String role = staff.role().name();
            if (!role.equals(jwt.getClaimAsString("role"))
                    || !staff.clinicId().toString().equals(jwt.getClaimAsString("clinic_id"))) {
                throw new UnauthenticatedException();
            }
            var principal = new JwtStaffPrincipal(staff.userId(), role, staff.clinicId(), staff.professionalId());
            return UsernamePasswordAuthenticationToken.authenticated(principal, null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        } catch (UnauthenticatedException | IllegalArgumentException ex) {
            throw new OAuth2AuthenticationException("invalid_token");
        }
    }

    private record JwtStaffPrincipal(UUID userId, String role, UUID clinicId, UUID professionalId)
            implements StaffPrincipal {}
}
