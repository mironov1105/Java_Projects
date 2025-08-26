package archiver.command;

import archiver.ConsoleHelper;
import archiver.ZipFileManager;
import archiver.exception.PathIsNotFoundException;
import archiver.exception.WrongZipFileException;

import java.nio.file.Path;
import java.nio.file.Paths;

public class ZipExtractCommand extends ZipCommand{
    @Override
    public void execute() throws Exception {
        try {
            ConsoleHelper.writeMessage("Распаковка архива");
            ZipFileManager manager = getZipFileManager();

            ConsoleHelper.writeMessage("Введите полное имя архива или директории для распаковки");
            Path path = Paths.get(ConsoleHelper.readString());

            manager.extractAll(path);

            ConsoleHelper.writeMessage("Архив распакован.");
        } catch (WrongZipFileException e){
            ConsoleHelper.writeMessage("Вы неверно указали имя файла или директории.");
        }
    }
}
