package archiver;

import archiver.exception.PathIsNotFoundException;
import archiver.exception.WrongZipFileException;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ZipFileManager {
    private Path zipFile;

    public ZipFileManager(Path zipFile) throws Exception {
        this.zipFile = zipFile;
    }

    public void createZip(Path source) throws Exception{
        Path zipDirectory = zipFile.getParent();
        if (Files.notExists(zipDirectory))
            Files.createDirectories(zipDirectory);

        try (ZipOutputStream zipOutputStream = new ZipOutputStream(Files.newOutputStream(zipFile))) {
            if (Files.isDirectory(source)){
                FileManager manager = new FileManager(source);
                List<Path> fileNames = manager.getFileList();

                for (Path fileName : fileNames){
                    addNewZipEntry(zipOutputStream, source, fileName);
                }
            } else if (Files.isRegularFile(source)) {
                addNewZipEntry(zipOutputStream, source.getParent(), source.getFileName());
            }else {
                throw new PathIsNotFoundException();
            }
        }
    }

    private void addNewZipEntry(ZipOutputStream zipOutputStream, Path filePath, Path fileName) throws Exception{
        Path fullPath = filePath.resolve(fileName);
        try (InputStream stream = Files.newInputStream(fileName)){
            ZipEntry entry = new ZipEntry(fileName.toString());
            zipOutputStream.putNextEntry(entry);

            copyData(stream, zipOutputStream);

            zipOutputStream.closeEntry();
        }
    }

    private void copyData(InputStream in, OutputStream out) throws Exception{
        byte[] buff = new byte[8 * 1024];
        int len;
        while ((len = in.read(buff)) > 0){
            out.write(buff, 0, len);
        }
    }

    public List<FileProperties> getFilesList() throws Exception {
        if (!Files.isRegularFile(zipFile)){
            throw new WrongZipFileException();
        }

        List<FileProperties> list = new ArrayList<>();

        try (ZipInputStream stream = new ZipInputStream(Files.newInputStream(zipFile))){
            ZipEntry entry = stream.getNextEntry();

            while (entry != null) {

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                copyData(stream, baos);

                FileProperties properties = new FileProperties(entry.getName(), entry.getSize(), entry.getCompressedSize(), entry.getMethod());
                list.add(properties);
                entry = stream.getNextEntry();
            }
        }

        return list;
    }

    public void extractAll(Path outputFolder) throws Exception{
        if (!Files.isRegularFile(zipFile)) throw new WrongZipFileException();

        try(ZipInputStream zipInputStream = new ZipInputStream(Files.newInputStream(zipFile))){
            if (Files.notExists(outputFolder)){
                Files.createDirectories(outputFolder);
            }

            ZipEntry entry = zipInputStream.getNextEntry();

            while (entry != null) {
                String fileName = entry.getName();
                Path fileFullName = outputFolder.resolve(fileName);

                Path parent = fileFullName.getParent();

                if (Files.notExists(parent))
                    Files.createDirectories(parent);

                try (OutputStream outputStream = Files.newOutputStream(fileFullName)){
                    copyData(zipInputStream, outputStream);
                }

                entry = zipInputStream.getNextEntry();
            }
        }
    }

    public void removeFiles(List<Path> pathList) throws Exception{
        if (!Files.isRegularFile(zipFile)) throw new WrongZipFileException();

        Path tempZipFile = Files.createTempFile(null, null);

        try (ZipOutputStream zipOutputStream = new ZipOutputStream(Files.newOutputStream(tempZipFile))){
            try (ZipInputStream zipInputStream = new ZipInputStream(Files.newInputStream(zipFile))){
                ZipEntry entry = zipInputStream.getNextEntry();

                while (entry != null){
                    Path archivedFile = Paths.get(entry.getName());

                    if (!pathList.contains(archivedFile)) {
                        String fileName = entry.getName();
                        zipOutputStream.putNextEntry(new ZipEntry(fileName));

                        copyData(zipInputStream, zipOutputStream);

                        zipOutputStream.closeEntry();
                        zipInputStream.closeEntry();
                    } else {
                        ConsoleHelper.writeMessage(String.format("Файл '%s' удален из архива.", archivedFile));
                    }
                    entry = zipInputStream.getNextEntry();
                }
            }
        }

        Files.move(tempZipFile, zipFile, StandardCopyOption.REPLACE_EXISTING);
    }

    public void removeFile(Path path) throws Exception{
        removeFiles(Collections.singletonList(path));
    }

    public void addFiles(List<Path> absolutePathList) throws Exception {
        if (!Files.isRegularFile(zipFile)) throw new WrongZipFileException();

        Path tempZipFile = Files.createTempFile(null, null);
        List<Path> archiveFiles = new ArrayList<>();

        try (ZipOutputStream zipOutputStream = new ZipOutputStream(Files.newOutputStream(tempZipFile))){
            try (ZipInputStream zipInputStream = new ZipInputStream(Files.newInputStream(zipFile))){
                ZipEntry entry = zipInputStream.getNextEntry();

                while (entry != null){
                    String fileName = entry.getName();
                    archiveFiles.add(Paths.get(fileName));

                    zipOutputStream.putNextEntry(new ZipEntry(fileName));
                    copyData(zipInputStream, zipOutputStream);

                    zipInputStream.closeEntry();
                    zipOutputStream.closeEntry();

                    entry = zipInputStream.getNextEntry();
                }
            }

            for (Path file : absolutePathList) {
                if (Files.isRegularFile(file)){
                    if (archiveFiles.contains(file.getFileName()))
                        ConsoleHelper.writeMessage(String.format("Файл '%s' уже существует в архиве.", file.toString()));
                    else {
                        addNewZipEntry(zipOutputStream, file.getParent(), file.getFileName());
                        ConsoleHelper.writeMessage(String.format("Файл '%s' добавлен в архиве.", file.toString()));
                    }
                } else throw new PathIsNotFoundException();
            }
        }

        Files.move(tempZipFile, zipFile, StandardCopyOption.REPLACE_EXISTING);
    }

    public void addFile(Path file) throws Exception{
        addFiles(Collections.singletonList(file));
    }
}
