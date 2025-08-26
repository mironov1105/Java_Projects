package myChat.client;

import myChat.chat.ConsoleHelper;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;

public class BotClient extends Client {
    public static void main(String[] args) {
        BotClient botClient = new BotClient();
        botClient.run();
    }

    @Override
    protected SocketThread getSocketThread(){
        return new BotSocketThread();
    }

    @Override
    protected boolean shouldSendTextFromConsole(){
        return false;
    }

    @Override
    protected String getUserName(){
        return "date_bot_" + (int)(Math.random() * 100);
    }
    public class BotSocketThread extends Client.SocketThread {
        @Override
        protected void clientMainLoop() throws IOException, ClassNotFoundException {
            sendTextMessage("Привет чатику. Я бот. Понимаю команды: дата, день, месяц, год, время, час, минуты, секунды.");
            super.clientMainLoop();
        }

        @Override
        protected void processIncomingMessage(String message){
            ConsoleHelper.writeMessage(message);
            if (!message.contains(":")) return;
            String[] date = message.split(":");
            for (int i = 0; i < date.length; i++){
                date[i] = date[i].trim();
            }

            SimpleDateFormat dateFormat;
            switch (date[1]){
                case "дата":
                    dateFormat = new SimpleDateFormat("d.MM.YYYY");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
                case "день":
                    dateFormat = new SimpleDateFormat("d");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
                case "месяц":
                    dateFormat = new SimpleDateFormat("MMMM");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
                case "год":
                    dateFormat = new SimpleDateFormat("YYYY");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
                case "время":
                    dateFormat = new SimpleDateFormat("H:mm:ss");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
                case "час":
                    dateFormat = new SimpleDateFormat("H");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
                case "минуты":
                    dateFormat = new SimpleDateFormat("m");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
                case "секунды":
                    dateFormat = new SimpleDateFormat("s");
                    sendTextMessage("Информация для " + date[0] + ": " + dateFormat.format(Calendar.getInstance().getTime()));
                    break;
            }
        }
    }
}
