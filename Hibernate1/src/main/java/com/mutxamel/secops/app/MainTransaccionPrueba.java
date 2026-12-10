package com.mutxamel.secops.app;

import com.mutxamel.secops.model.CuentaPrueba;
import com.mutxamel.secops.util.GestionPersistencia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.math.BigDecimal;

public class MainTransaccionPrueba {
    public static void main(String[] args) {
        Long idAna = null;
        Long idLuis = null;

        // Parte B: crear las cuentas
        EntityManager em = GestionPersistencia.crearEntityManager();
        EntityTransaction tx = null;
        try {
            tx = em.getTransaction();
            tx.begin();

            // Creamos las cuentas con su correspondiente nombre de titular y su valor en las cuentas
            CuentaPrueba ana = new CuentaPrueba("Ana", new BigDecimal("500"));
            CuentaPrueba luis = new CuentaPrueba("Luis", new BigDecimal("500"));

            // Guardamos las cuentas
            em.persist(ana);
            em.persist(luis);

            tx.commit();

            idAna = ana.getId();
            idLuis = luis.getId();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }

        // Parte C: Realizamos la transferencia correcta
        em = GestionPersistencia.crearEntityManager();
        tx = null;
        try {
            tx = em.getTransaction();
            tx.begin();

            // Buscamos las cuentas de Ana (origen) y de Luis (destino)
            CuentaPrueba origen = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba destino = em.find(CuentaPrueba.class, idLuis);
            BigDecimal importe = new BigDecimal("100");

            // Comprueba que existen y que hay dinero
            if (origen == null || destino == null) {
                throw new IllegalStateException("Cuenta no encontrada");
            }
            // Comprobamos que la cuenta de origen (Ana) tiene dinero
            if (origen.getSaldo().compareTo(importe) < 0) {
                throw new IllegalStateException("Saldo insuficiente");
            }

            origen.setSaldo(origen.getSaldo().subtract(importe)); // Restamos 100 a la cuenta de Ana
            destino.setSaldo(destino.getSaldo().add(importe)); // Sumamos 100 a la cuenta de Luis

            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }

        // Comprobamos los saldos con un EntityManager nuevo
        em = GestionPersistencia.crearEntityManager();
        try {
            // Buscamos las cuentas de Luis y Ana
            CuentaPrueba a = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba b = em.find(CuentaPrueba.class, idLuis);

            // Obtenemos los saldos de ambas cuentas
            System.out.println("--- Transferencia correcta ---");
            System.out.println("Ana: " + a.getSaldo());
            System.out.println("Luis: " + b.getSaldo());
        } finally {
            em.close();
        }

        // Parte D: Realizamos la transferencia con fallo
        em = GestionPersistencia.crearEntityManager();
        tx = null;
        try {
            tx = em.getTransaction();
            tx.begin();

            // Buscamos las cuentas
            CuentaPrueba origen = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba destino = em.find(CuentaPrueba.class, idLuis);

            // Asignamos un importe
            BigDecimal importe = new BigDecimal("100");
            boolean fallo = true;

            origen.setSaldo(origen.getSaldo().subtract(importe));
            em.flush();

            if (fallo) {
                throw new RuntimeException("Fallo simulado");
            }

            // Añadimos el importe (100) a la cuenta de destino
            destino.setSaldo(destino.getSaldo().add(importe));
            tx.commit();
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
                System.out.println("Rollback realizado");
            }
            e.printStackTrace();
        } finally {
            em.close();
        }

        // Comprobamos que los saldos de ambas cuentas no han cambiado
        em = GestionPersistencia.crearEntityManager();
        try {
            // Realizamos la busqueda de las cuentas
            CuentaPrueba a = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba b = em.find(CuentaPrueba.class, idLuis);

            // Sacamos los saldos
            System.out.println("--- Tras el fallo ---");
            System.out.println("Ana: " + a.getSaldo());
            System.out.println("Luis: " + b.getSaldo());
        } finally {
            em.close();
        }
        GestionPersistencia.cerrar();
    }
}
