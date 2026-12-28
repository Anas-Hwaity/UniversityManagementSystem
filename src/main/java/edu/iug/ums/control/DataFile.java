package edu.iug.ums.control;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class DataFile {
    public static UniversityManagement load(File file) throws IOException, ClassNotFoundException {
        File backup = new File(file.getPath() + ".bak");
        if (!file.exists() && backup.exists()) {
            if (!backup.renameTo(file)) throw new IOException("Cannot restore the backup file.");
        }
        if (!file.exists()) {
            UniversityManagement system = UniversityManagement.sampleData();
            save(file, system);
            return system;
        }
        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object data = input.readObject();
            if (!(data instanceof UniversityManagement)) throw new IOException("Invalid data file.");
            return (UniversityManagement) data;
        }
    }

    public static void save(File file, UniversityManagement system) throws IOException {
        File temp = new File(file.getPath() + ".tmp");
        File backup = new File(file.getPath() + ".bak");
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(temp))) {
            output.writeObject(system);
        }

        if (file.exists()) {
            if (backup.exists() && !backup.delete()) throw new IOException("Cannot remove the old backup.");
            if (!file.renameTo(backup)) throw new IOException("Cannot back up the data file.");
        }

        if (!temp.renameTo(file)) {
            if (backup.exists() && !backup.renameTo(file))
                throw new IOException("Cannot restore the data file. The backup is still available.");
            throw new IOException("Cannot save the new data file.");
        }

        if (backup.exists()) backup.delete();
    }
}
