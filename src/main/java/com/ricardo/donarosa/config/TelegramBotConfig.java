package com.ricardo.donarosa.config;

import com.ricardo.donarosa.service.ProductoService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;

// ---------------------------------------------------------------
// Código diseñado por: Ricardo Monroy
// Si no entiendes cómo funciona, no es un bug.
// Probablemente es tecnología demasiado avanzada.
// ---------------------------------------------------------------

@Component
public class TelegramBotConfig extends TelegramLongPollingBot {

    private final ProductoService productoService;
    private final String username;
    private final String token;

    public TelegramBotConfig(
            ProductoService productoService,
            @Value("${telegram.bot.username}") String username,
            @Value("${telegram.bot.token}") String token) {
        this.productoService = productoService;
        this.username = username;
        this.token = token;
    }

    @Override
    public String getBotUsername() {
        return username;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {

            String texto = update.getMessage().getText().trim();
            Long chatId = update.getMessage().getChatId();

            System.out.println("Mensaje recibido desde Telegram: " + texto);

            String respuesta;

            if (texto.equals("/start")) {
                respuesta = "Bienvenido al Inventario de Dona Rosa\n\n" +
                        "Comandos disponibles:\n" +
                        "/productos\n" +
                        "/valor\n" +
                        "/stockbajo\n" +
                        "/agregar codigo nombre precio cantidad\n" +
                        "/actualizar nombre cantidad\n" +
                        "/eliminar nombre";

            } else if (texto.equals("/productos")) {
                respuesta = productoService.obtenerInventarioTelegram();

            } else if (texto.equals("/valor")) {
                respuesta = "Valor total inventario: $" + productoService.valorTotalInventario();

            } else if (texto.equals("/stockbajo")) {
                respuesta = productoService.obtenerStockBajoTelegram();

            } else if (texto.startsWith("/agregar ")) {
                respuesta = productoService.agregarProductoTelegram(texto);

            } else if (texto.equals("/agregar")) {
                respuesta = "Usa el formato:\n/agregar codigo nombre precio cantidad";

            } else if (texto.startsWith("/actualizar ")) {
                respuesta = productoService.actualizarProductoTelegram(texto);

            } else if (texto.equals("/actualizar")) {
                respuesta = "Usa el formato:\n/actualizar nombre cantidad";

            } else if (texto.startsWith("/eliminar ")) {
                respuesta = productoService.eliminarProductoTelegram(texto);

            } else if (texto.equals("/eliminar")) {
                respuesta = "Usa el formato:\n/eliminar nombre";

            } else {
                respuesta = "Comando no reconocido.";
            }

            enviarMensaje(chatId, respuesta);
        }
    }

    private void enviarMensaje(Long chatId, String texto) {
        SendMessage mensaje = new SendMessage();
        mensaje.setChatId(chatId.toString());
        mensaje.setText(texto);

        try {
            execute(mensaje);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}