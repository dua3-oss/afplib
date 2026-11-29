package com.dua3.afp.samples;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;

import com.dua3.afp.lib.base.AfpObject;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;

public final class DumpAFP {

    private DumpAFP() {}

    public static void main(String[] args) {
        try (AfpInputStream in = new AfpInputStream(
                new BufferedInputStream(new FileInputStream(args[0])))) {

            SF sf;
            while ((sf = in.readStructuredField()) != null) {
                System.out.print(sf.getClass().getSimpleName() + "  ");
                printAttributes(sf);
                System.out.println();
                printContents(sf, 2);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void printAttributes(AfpObject object) {
        object.attributes().forEach((name, value) -> System.out.print(name + ":" + value + ","));
    }

    private static void printContents(AfpObject object, int indent) {
        for (AfpObject child : object.contents()) {
            for (int i = 0; i < indent; i++) System.out.print(" ");
            System.out.print(child.getClass().getSimpleName() + "  ");
            printAttributes(child);
            System.out.println();
            printContents(child, indent + 2);
        }
    }

}
