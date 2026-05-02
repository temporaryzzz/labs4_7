import lsfusion.base.file.FileData;
import lsfusion.base.file.RawFileData;
import lsfusion.server.data.sql.exception.SQLHandledException;
import lsfusion.server.language.ScriptingLogicsModule;
import lsfusion.server.logics.action.controller.context.ExecutionContext;
import lsfusion.server.logics.classes.ValueClass;
import lsfusion.server.logics.property.classes.ClassPropertyInterface;
import lsfusion.server.physics.dev.integration.internal.to.InternalAction;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Iterator;

public class EncodeFileAction extends InternalAction {
    private final ClassPropertyInterface fileInterface;
    private final ClassPropertyInterface keyInterface;
    public EncodeFileAction(ScriptingLogicsModule LM, ValueClass... classes) {
        super(LM, classes);

        Iterator<ClassPropertyInterface> i = interfaces.iterator();

        fileInterface = i.next();
        keyInterface = i.next();
    }

    @Override
    protected void executeInternal(ExecutionContext<ClassPropertyInterface> context) throws SQLException, SQLHandledException {
    try {
        FileData file = (FileData) context.getKeyValue(fileInterface).getValue();
        byte[] fileBytes = file.getBytes();

        String key = (String)context.getKeyValue(keyInterface).getValue();

        byte[] keyBytes = Arrays.copyOf(key.getBytes(StandardCharsets.UTF_8),16);
        SecretKeySpec secretKey = new SecretKeySpec(keyBytes, "AES");

        Cipher cipher = Cipher.getInstance("AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey);

        byte[] encryptedBytes = cipher.doFinal(fileBytes);

        RawFileData fileData = new RawFileData(encryptedBytes);
        findProperty("encodedFile[]").change(fileData,context);
        findProperty("encodedFileText").change(new String(encryptedBytes), context);

    } catch (Exception e) {
        throw new RuntimeException(e);
    }
    }
}
