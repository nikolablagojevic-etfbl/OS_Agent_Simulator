package src.vfs;

import src.vfs.exceptions.ReadOnlyException;

import java.io.*;
import java.util.ArrayList;

public class VFS {
    private ArrayList<Mount> mounts;
    private ArrayList<VirtualFile> virtualFiles;

    private final char fileSeparator = '/';

    public VFS() {
        mounts = new ArrayList<>();
        virtualFiles = new ArrayList<>();

    }

    public String readFile(File file) throws IOException {
        String content = "";

        BufferedReader reader =
                new BufferedReader(new FileReader(file));

        String line;

        while ((line = reader.readLine()) != null) {
            content += line;
            content += System.lineSeparator();
        }

        reader.close();

        return content;
    }

    private void scanForFiles(File directory, String virtualPath, String mode) {

        String[] fileNames = directory.list();

        if (fileNames == null)
            return;

        for (int i = 0; i < fileNames.length; i++) {

            File file = new File(directory, fileNames[i]);

            String newVirtualPath =
                    virtualPath + fileSeparator + fileNames[i];

            if (file.isFile()) {

                try {
                    String content = readFile(file);
                    VirtualFile vFile =
                            new VirtualFile(newVirtualPath, content, mode);

                    virtualFiles.add(vFile);
                } catch (IOException e) {
                    e.printStackTrace();
                }

            } else if (file.isDirectory()) {

                scanForFiles(file, newVirtualPath, mode);
            }
        }
    }


    public void mount(String source, String target, String mode) {

        Mount m = new Mount(source, target, mode);
        mounts.add(m);

        scanForFiles(new File(source), target, mode);
    }

    public VirtualFile getFile(String path) {
        for (VirtualFile vf : virtualFiles) {
            if (vf.getPath().equals(path)) {
                return vf;
            }
        }

        return null;
    }

    public void write(String path, String content) throws ReadOnlyException{
        VirtualFile vf = getFile(path);
        if(vf.getMode().equals("ro")) throw new ReadOnlyException();

        vf.setContent(content);
    }

    public void append(String path, String content) throws ReadOnlyException {
        VirtualFile vf = getFile(path);
        if(vf.getMode().equals("ro")) throw new ReadOnlyException();

        String tempContent = vf.getContent();
        //tempContent+= System.lineSeparator();
        tempContent += content;

        vf.setContent(tempContent);
    }

    public String read(String path) {
        VirtualFile vf = getFile(path);
        return vf.getContent();
    }

    public void printFiles() {
        PrintWriter writer = new PrintWriter(System.out);

        for(VirtualFile vf : virtualFiles) {
            writer.printf("%s: %n", vf.getPath(), vf.getMode());
            writer.printf("%s %n", vf.getContent());
            writer.println("");
            writer.flush();
        }


    }

}