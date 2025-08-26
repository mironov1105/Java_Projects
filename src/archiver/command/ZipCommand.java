package archiver.command;

import archiver.ConsoleHelper;
import archiver.ZipFileManager;

import java.nio.file.Paths;

public abstract class ZipCommand implements Command{
    public ZipFileManager getZipFileManager() throws Exception{
        ConsoleHelper.writeMessage("Введите полный путь файла");
        String path = ConsoleHelper.readString();
        ZipFileManager manager = new ZipFileManager(Paths.get(path));

        return manager;
    }
}
