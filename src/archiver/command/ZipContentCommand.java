package archiver.command;

import archiver.ConsoleHelper;
import archiver.FileProperties;
import archiver.ZipFileManager;

import java.util.List;

public class ZipContentCommand extends ZipCommand{
    @Override
    public void execute() throws Exception {
        ConsoleHelper.writeMessage("росмотр содержимого архива.");

        ZipFileManager manager = getZipFileManager();
        ConsoleHelper.writeMessage("Содержимое архива:");

        List<FileProperties> fileProperties = manager.getFilesList();

        for (FileProperties properties : fileProperties){
            ConsoleHelper.writeMessage(properties.toString());
        }

        ConsoleHelper.writeMessage("Содержимое архива прочитано.");
    }
}
