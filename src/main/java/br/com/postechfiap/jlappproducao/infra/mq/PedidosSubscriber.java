package br.com.postechfiap.jlappproducao.infra.mq;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.core.JsonProcessingException;
import br.com.postechfiap.jlappproducao.shared.logger.log.Logger;
import br.com.postechfiap.jlappproducao.usecase.producao.ProducaoUseCase;

@Component
public class PedidosSubscriber {

  private final ProducaoUseCase producaoUseCase;

  private final Logger log;

  public PedidosSubscriber(ProducaoUseCase producaoUseCase, Logger log) {
    this.producaoUseCase = producaoUseCase;
    this.log = log;
  }

  // Sem catch: falha volta para o container, que faz retry e depois manda para cozinha-mq.dlq.
  @RabbitListener(queues = "${mq.queues.cozinha}")
  public void receive(String message) throws JsonProcessingException {
    log.info("Pedido para produção recebido da fila: {}", message);
    producaoUseCase.processarPedido(message);
  }
}
