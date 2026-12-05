package br.com.postechfiap.jlappproducao.infra.mq;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitOperations;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.fasterxml.jackson.core.JsonProcessingException;
import br.com.postechfiap.jlappproducao.domain.producao.dto.ProducaoDTO;

@ExtendWith(MockitoExtension.class)
class PedidoPublisherTest {

  @Mock
  private RabbitTemplate rabbitTemplate;

  @Mock
  private Queue statusPedidoQueue;

  @InjectMocks
  private PedidoPublisher pedidoPublisher;

  @Test
  @SuppressWarnings("unchecked")
  void sendPublicaEAguardaConfirmDoBroker() throws JsonProcessingException {
    when(statusPedidoQueue.getName()).thenReturn("status-pedidos-mq");
    when(rabbitTemplate.invoke(any(RabbitOperations.OperationsCallback.class)))
        .thenAnswer(inv -> ((RabbitOperations.OperationsCallback<Object>) inv.getArgument(0))
            .doInRabbit(rabbitTemplate));

    pedidoPublisher.send(new ProducaoDTO());

    verify(rabbitTemplate).convertAndSend(eq("status-pedidos-mq"), any(String.class));
    verify(rabbitTemplate).waitForConfirmsOrDie(PedidoPublisher.TIMEOUT_CONFIRM_MS);
  }

  @Test
  void convertIntoJsonSerializaEvento() throws JsonProcessingException {
    assertTrue(pedidoPublisher.convertIntoJson(new ProducaoDTO()).contains("\"estado\""));
  }
}
