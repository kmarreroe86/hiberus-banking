package com.hiberus.bank.hiberus_banking.config;

import java.time.Clock;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.hiberus.bank.hiberus_banking.application.port.in.GetPaymentOrderStatusUseCase;
import com.hiberus.bank.hiberus_banking.application.port.in.GetPaymentOrderUseCase;
import com.hiberus.bank.hiberus_banking.application.port.in.InitiatePaymentOrderUseCase;
import com.hiberus.bank.hiberus_banking.application.port.out.PaymentOrderRepositoryPort;
import com.hiberus.bank.hiberus_banking.application.service.GetPaymentOrderService;
import com.hiberus.bank.hiberus_banking.application.service.GetPaymentOrderStatusService;
import com.hiberus.bank.hiberus_banking.application.service.InitiatePaymentOrderService;

@Configuration
public class BeanConfig {

  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }

  @Bean
  public InitiatePaymentOrderService.PaymentBusinessIdGenerator paymentBusinessIdGenerator() {      
      AtomicLong sequence = new AtomicLong(1);
      return () -> String.format("PO-%04d", sequence.getAndIncrement());      
  }

  @Bean
  public InitiatePaymentOrderUseCase initiatePaymentOrderUseCase(
      PaymentOrderRepositoryPort repo,
      InitiatePaymentOrderService.PaymentBusinessIdGenerator businessIdGen,
      Clock clock
  ) {
    return new InitiatePaymentOrderService(repo, businessIdGen, clock);
  }

  @Bean
  public GetPaymentOrderUseCase getPaymentOrderUseCase(PaymentOrderRepositoryPort repo) {
    return new GetPaymentOrderService(repo);
  }

  @Bean
  public GetPaymentOrderStatusUseCase getPaymentOrderStatusUseCase(PaymentOrderRepositoryPort repo) {
    return new GetPaymentOrderStatusService(repo);
  }
}