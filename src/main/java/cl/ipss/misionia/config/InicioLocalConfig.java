package cl.ipss.misionia.config;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import cl.ipss.misionia.entity.Desafio;
import cl.ipss.misionia.service.BancoFortalecimiento;
import cl.ipss.misionia.service.DesafioService;
import cl.ipss.misionia.service.UsuarioService;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Configuration(proxyBeanMethods = false)
class InicioLocalConfig {
    @Bean
    @Profile({"demo-local", "preparar-demo"})
    static BeanFactoryPostProcessor validarConfiguracionLocal(Environment entorno) {
        return factory -> {
            if (!"never".equalsIgnoreCase(entorno.getProperty("spring.sql.init.mode"))) {
                throw new IllegalStateException("Los perfiles locales requieren spring.sql.init.mode=never.");
            }
            boolean preparar = entorno.matchesProfiles("preparar-demo");
            if (preparar && entorno.matchesProfiles("demo-local")) {
                throw new IllegalStateException("Usa un solo perfil local a la vez.");
            }
            String esquema = preparar ? "update" : "validate";
            if (!esquema.equalsIgnoreCase(entorno.getProperty("spring.jpa.hibernate.ddl-auto"))) {
                throw new IllegalStateException("Este perfil local requiere ddl-auto=" + esquema + ".");
            }
            if (preparar) {
                if (!"jdbc:h2:file:./data/misionia".equals(entorno.getProperty("spring.datasource.url"))
                        || !Files.notExists(Path.of("data", "misionia.mv.db"), LinkOption.NOFOLLOW_LINKS)) {
                    throw new IllegalStateException("La preparación requiere que data/misionia.mv.db aún no exista.");
                }
                if (entorno.getProperty("MISIONIA_DOCENTE_CORREO", "").isBlank()
                        || !UsuarioService.claveValida(entorno.getProperty("MISIONIA_DOCENTE_CLAVE", ""))) {
                    throw new IllegalStateException("Configura las credenciales privadas del docente inicial.");
                }
            }
        };
    }

    @Bean
    @Profile("!demo-local")
    ApplicationListener<ApplicationReadyEvent> importarFortalecimiento(BancoFortalecimiento banco) {
        return evento -> banco.importarBancoInicial();
    }

    @Bean
    @Profile("preparar-demo")
    ApplicationRunner prepararDiagnostico(DesafioService desafios, ObjectMapper json,
            PlatformTransactionManager transacciones) {
        return args -> {
            List<Desafio> inicial;
            try (var archivo = new ClassPathResource("diagnostico/banco-inicial.json").getInputStream()) {
                inicial = json.readValue(archivo, new TypeReference<>() {});
            }
            if (!inicial.stream().map(Desafio::getOrdenDiagnostico).toList()
                    .equals(IntStream.rangeClosed(1, 8).boxed().toList())) {
                throw new IllegalStateException("El banco inicial debe contener las ocho misiones en orden.");
            }
            new TransactionTemplate(transacciones).executeWithoutResult(estado -> {
                if (!desafios.listarTodos().isEmpty()) {
                    throw new IllegalStateException("La preparación solo admite un banco de desafíos vacío.");
                }
                inicial.forEach(desafios::crear);
            });
        };
    }
}
