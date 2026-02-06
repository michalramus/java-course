package org.example;


import toys.Toy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {


        Random rand = new Random();
        List<Toy> toys = new ArrayList<Toy>();

        final int toysNum = 30;
        for (int i = 0; i < toysNum; i++) {

            switch (rand.nextInt(5))
            {
                case 0:
                    toys.add(new toys.Ball());
                    break;
                case 1:
                    toys.add(new toys.Bear());
                    break;
                case 2:
                    toys.add(new toys.Car());
                    break;
                case 3:
                    toys.add(new toys.Guitar());
                    break;
                case 4:
                    toys.add(new toys.Rattle());
                    break;
                default:
                    System.out.println("Unknown toy");
            }
        }
        for (Toy toy : toys) {
            toy.makeNoise();
        }
    }
}