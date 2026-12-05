package br.com.postechfiap.jlappproducao.usecase.producao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import br.com.postechfiap.jlappproducao.domain.producao.dto.ProducaoDTO;
import br.com.postechfiap.jlappproducao.domain.producao.gateway.IProducaoGateway;
import br.com.postechfiap.jlappproducao.infra.mq.PedidoPublisher;
import br.com.postechfiap.jlappproducao.shared.logger.log.Logger;

@Service
public class ProducaoUseCase {

  @Autowired
  private IProducaoGateway producaoGateway;

  @Autowired
  private PedidoPublisher pedidoPublisher;

  @Autowired
  private Logger log;



  // Idempotente por numeroPedido: mensagem repetida é confirmada sem efeito. Falha de parse ou
  // de banco sobe para o listener (retry e depois DLQ).
  public void processarPedido(String message) throws JsonProcessingException {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    ProducaoDTO producaoDTO = mapper.readValue(message, ProducaoDTO.class);

    if (producaoGateway.existePedido(producaoDTO.getNumeroPedido())) {
      log.info("Pedido {} já está na produção: mensagem repetida ignorada.",
          producaoDTO.getNumeroPedido());
      return;
    }

    ProducaoDTO dto = producaoGateway.inserir(producaoDTO);
    log.info("Pedido para produção recebido e processado com sucesso: {}", dto);
  }

  public ProducaoDTO buscaPedidoNumeroPedido(String numero_pedido) {

    ProducaoDTO dto = producaoGateway.buscaPedidoNumeroPedido(numero_pedido);

    log.info("Pedido encontrado! {}", dto);

    return dto;
  }


  public ProducaoDTO atualizar(ProducaoDTO producaoDTO, String numero_pedido) {
    ProducaoDTO buscaPedidoNumeroPedido = this.buscaPedidoNumeroPedido(numero_pedido);

    buscaPedidoNumeroPedido.getEstado().validarTransicaoPara(producaoDTO.getEstado());
    buscaPedidoNumeroPedido.setEstado(producaoDTO.getEstado());

    ProducaoDTO dto = producaoGateway.atualizar(buscaPedidoNumeroPedido);

    try {
      pedidoPublisher.send(dto);
      log.info("Pedido enviado para fila status-pedidos-mq: {}", dto.toString());
    } catch (JsonProcessingException e) {
      throw new IllegalStateException("Falha ao serializar o status do pedido " + numero_pedido, e);
    }
    return dto;
  }

}
