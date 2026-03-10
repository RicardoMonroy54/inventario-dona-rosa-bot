package com.ricardo.donarosa.config;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

@Component
public class TelegramBotInitializer {

    private final TelegramBotConfig telegramBotConfig;

    public TelegramBotInitializer(TelegramBotConfig telegramBotConfig) {
        this.telegramBotConfig = telegramBotConfig;
    }

    @PostConstruct
    public void init() {
        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(telegramBotConfig);
            System.out.println("Bot de Telegram registrado correctamente");
        } catch (Exception e) {
            System.out.println("Error al registrar el bot de Telegram");
            e.printStackTrace();
        }
    }
}