package afp.hello;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.Comment;
import com.dua3.afp.lib.afplib.EDT;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;


public final class HelloWorld {

    private HelloWorld() {}

    public static void main(String[] args) {
        try (AfpOutputStream aout = new AfpOutputStream(new FileOutputStream("hello.afp"))) {

            BDT bdt = AfplibFactory.INSTANCE.createBDT();
            bdt.setDocName("HELLOWLD");
            Comment comment = AfplibFactory.INSTANCE.createComment();
            comment.setComment("My first AFPLib Program");
            bdt.getTriplets().add(comment);

            aout.writeStructuredField(bdt);

            EDT edt = AfplibFactory.INSTANCE.createEDT();
            edt.setDocName("HELLOWLD");
            aout.writeStructuredField(edt);

        } catch (IOException e) {
            e.printStackTrace();
        }

        try (AfpInputStream ain = new AfpInputStream(new FileInputStream("hello.afp"))) {

            BDT bdt = (BDT) ain.readStructuredField();
            EDT edt = (EDT) ain.readStructuredField();

            System.out.println(bdt.getDocName());
            System.out.println(bdt.getReserved());
            System.out.println(bdt.getTriplets().size());
            System.out.println(((Comment) bdt.getTriplets().getFirst()).getComment());

            System.out.println(edt.getDocName());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
