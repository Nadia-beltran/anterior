package ar.edu.turnos.infrastructure.seed;

import ar.edu.turnos.domain.model.*;
import ar.edu.turnos.domain.port.*;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.UUID;

@Component
@Profile("dev")
public class DevDataSeeder implements ApplicationRunner {

    private final ClinicRepository clinicRepository;
    private final ProfessionalRepository professionalRepository;
    private final ChairRepository chairRepository;
    private final ServiceRepository serviceRepository;
    private final PatientRepository patientRepository;
    private final WorkingHoursRepository workingHoursRepository;
    private final UserRepository userRepository;

    public DevDataSeeder(ClinicRepository clinicRepository,
                         ProfessionalRepository professionalRepository,
                         ChairRepository chairRepository,
                         ServiceRepository serviceRepository,
                         PatientRepository patientRepository,
                         WorkingHoursRepository workingHoursRepository,
                         UserRepository userRepository) {
        this.clinicRepository = clinicRepository;
        this.professionalRepository = professionalRepository;
        this.chairRepository = chairRepository;
        this.serviceRepository = serviceRepository;
        this.patientRepository = patientRepository;
        this.workingHoursRepository = workingHoursRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (clinicRepository.findBySlug("demo").isPresent()) {
            return;
        }

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

        Clinic clinic = new Clinic();
        clinic.setName("Clínica Demo");
        clinic.setSlug("demo");
        clinic.setCancellationHours(24);
        clinic = clinicRepository.save(clinic);

        Professional prof = new Professional(clinic.getId(), "Dra. Demo Uno");
        prof = professionalRepository.save(prof);

        Chair chair = new Chair(clinic.getId(), "Sillón 1");
        chairRepository.save(chair);

        serviceRepository.save(new Service(clinic.getId(), "Consulta", 30));
        serviceRepository.save(new Service(clinic.getId(), "Limpieza", 40));
        serviceRepository.save(new Service(clinic.getId(), "Obturación", 45));

        Patient p1 = new Patient(clinic.getId(), "00000001", "Paciente Ficticio A");
        patientRepository.save(p1);
        Patient p2 = new Patient(clinic.getId(), "00000002", "Paciente Ficticio B");
        patientRepository.save(p2);

        for (int d = 1; d <= 5; d++) {
            WorkingHours wh = new WorkingHours(prof.getId(), d, LocalTime.of(9, 0), LocalTime.of(18, 0));
            workingHoursRepository.save(wh);
        }

        User recep = new User(clinic.getId(), "recepcion@demo.test",
                encoder.encode("demo1234"), "Recepción Demo", Role.RECEPTION);
        userRepository.save(recep);

        User dentist = new User(clinic.getId(), "odontologo@demo.test",
                encoder.encode("demo1234"), "Odontólogo Demo", Role.DENTIST);
        dentist.setProfessionalId(prof.getId());
        userRepository.save(dentist);
    }
}
