package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class AfpWireFormatTest {
    // SHA-256 of the bytes written by the original codec after reading each file.
    private static final Map<String, String> EXPECTED = Map.of(
            "C0X00006.afp", "11a4cecb989296218d9b2107a457030f7e65b9387f00839c24643fb7e13f59be",
            "IPDSpan.afp", "fe9b9cdfa5df7fb0b134f4d9d7ff85648704119cbd80111e89048cbd9f6b075d",
            "asciiAndEbcdicComment.afp", "e049402dcf05179bf0df636b6576a2692f4b2cac10fcb57577581e2ce5337012",
            "asciiComment.afp", "7b218c00d4a24445ff700fe76ce56b391ace1ca2ecb56c34ef8e87cca2379c5d",
            "bim.afp", "b5135adb060f57c3164751939567f6de549b9f9a85f320b3b017e3acf4037795",
            "cs.afp", "bff893e02c1ec88b6e4aa950c9bc59c7be71f14ae627d4904f16656e75b011cd",
            "fnirg10.afp", "b4c83d080fc5cdbb14126276da12d39530ab91f755947a1281c4febed5b06e1a",
            "repeatingGroupVariableLength.afp", "5318350628af76d08fcbcecb75b403a697b18c8bb428e16ff373f959fb8bad13",
            "unknownSF.afp", "dcee32cb74ee435e163b3811d9733161e9a48569036a87ab15cc36fd46f9d5d5");

    @Test
    public void writesTheSameBytesAsTheOriginalCodec() throws Exception {
        var sha256 = MessageDigest.getInstance("SHA-256");
        for (var fixture : EXPECTED.entrySet()) {
            var bytes = new ByteArrayOutputStream();
            try (var in = new AfpInputStream(Files.newInputStream(Path.of("testdata", fixture.getKey())));
                 var out = new AfpOutputStream(bytes)) {
                SF field;
                while ((field = in.readStructuredField()) != null) {
                    out.writeStructuredField(field);
                }
            }
            assertEquals(fixture.getValue(),
                    HexFormat.of().formatHex(sha256.digest(bytes.toByteArray())), fixture.getKey());
        }
    }
}
