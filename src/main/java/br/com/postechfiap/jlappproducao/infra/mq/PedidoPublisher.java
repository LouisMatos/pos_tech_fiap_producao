package br.com.postechfiap.jlappproducao.infra.mq;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import br.com.postechfiap.jlappproducao.domain.producao.dto.ProducaoDTO;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PedidoPublisher {

  private final RabbitTemplate rabbitTemplate;
  private final Queue statusPedidoQueue;


  static final long TIMEOUT_CONFIRM_MS = 5000;

  // Publisher confirm (spring.rabbitmq.publisher-confirm-type=simple): nack ou timeout vira
  // exceção para quem chamou, em vez de sucesso silencioso.
  public void send(ProducaoDTO producaoDTO) throws JsonProcessingException {
    String json = convertIntoJson(producaoDTO);
    rabbitTemplate.invoke(ops -> {
      ops.convertAndSend(statusPedidoQueue.getName(), json);
      ops.waitForConfirmsOrDie(TIMEOUT_CONFIRM_MS);
      return null;
    });
  }

  public String convertIntoJson(ProducaoDTO producaoDTO) throws JsonProcessingException {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    return mapper.writeValueAsString(producaoDTO);
  }

}
