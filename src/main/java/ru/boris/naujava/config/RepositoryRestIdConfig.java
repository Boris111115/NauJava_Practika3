package ru.boris.naujava.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import ru.boris.naujava.entity.AmbulanceTeam;
import ru.boris.naujava.entity.Hospital;
import ru.boris.naujava.entity.MedicalStaff;
import ru.boris.naujava.entity.Patient;

@Configuration
public class RepositoryRestIdConfig implements RepositoryRestConfigurer {
    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        config.exposeIdsFor(Patient.class, Hospital.class, AmbulanceTeam.class, MedicalStaff.class);
    }
}
