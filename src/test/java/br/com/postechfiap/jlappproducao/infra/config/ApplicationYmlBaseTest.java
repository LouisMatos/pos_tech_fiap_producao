package br.com.postechfiap.jlappproducao.infra.config;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

/**
 * hom/prod nao tem application-{env}.yml: tudo que o MQConfig injeta precisa estar no base.
 */
class ApplicationYmlBaseTest {

  @Test
  void baseYmlDefineChavesDoMqUsadasPeloMqConfig() {
    YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
    yaml.setResources(new ClassPathResource("application.yml"));
    Properties props = yaml.getObject();

    assertNotNull(props);
    for (String key : new String[] {"mq.queues.cozinha", "mq.queues.statuspedidos",
        "mq.exchanges.direct", "mq.routing.key.statuspedidos", "mq.routing.key.cozinha",
        "spring.jpa.hibernate.ddl-auto"}) {
      assertNotNull(props.getProperty(key), "faltando no application.yml: " + key);
    }
  }
}
