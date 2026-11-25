package ar.edu.turnos.infrastructure.persistence.adapter;

import ar.edu.turnos.domain.model.User;
import ar.edu.turnos.domain.port.UserRepository;
import ar.edu.turnos.infrastructure.persistence.jpa.UserJpaEntity;
import ar.edu.turnos.infrastructure.persistence.mapper.UserMapper;
import ar.edu.turnos.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserRepositoryAdapter implements UserRepository {
    private final UserJpaRepository jpa;
    public UserRepositoryAdapter(UserJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Optional<User> findById(UUID id) { return jpa.findById(id).map(UserMapper::toDomain); }
    @Override
    public User save(User entity) { return UserMapper.toDomain(jpa.save(UserMapper.toJpa(entity))); }
    @Override
    public void delete(User entity) { jpa.deleteById(entity.getId()); }
    @Override
    public List<User> findAll() { return jpa.findAll().stream().map(UserMapper::toDomain).toList(); }
    @Override
    public Optional<User> findByEmail(String email) { return jpa.findByEmail(email).map(UserMapper::toDomain); }
    @Override
    public List<User> findAllByClinicId(UUID clinicId) { return jpa.findAllByClinicId(clinicId).stream().map(UserMapper::toDomain).toList(); }
}
