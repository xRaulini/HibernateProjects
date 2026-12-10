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

            CuentaPrueba ana = new CuentaPrueba("Ana", new BigDecimal("500"));
            CuentaPrueba luis = new CuentaPrueba("Luis", new BigDecimal("500"));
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

        // Parte C: transferencia correcta
        em = GestionPersistencia.crearEntityManager();
        tx = null;
        try {
            tx = em.getTransaction();
            tx.begin();

            CuentaPrueba origen = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba destino = em.find(CuentaPrueba.class, idLuis);
            BigDecimal importe = new BigDecimal("100");

            // Comprueba que existen y que hay dinero
            if (origen == null || destino == null) {
                throw new IllegalStateException("Cuenta no encontrada");
            }
            if (origen.getSaldo().compareTo(importe) < 0) {
                throw new IllegalStateException("Saldo insuficiente");
            }

            origen.setSaldo(origen.getSaldo().subtract(importe));
            destino.setSaldo(destino.getSaldo().add(importe));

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
            CuentaPrueba a = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba b = em.find(CuentaPrueba.class, idLuis);
            System.out.println("--- Transferencia correcta ---");
            System.out.println("Ana: " + a.getSaldo());
            System.out.println("Luis: " + b.getSaldo());
        } finally {
            em.close();
        }

        // Parte D: transferencia con fallo
        em = GestionPersistencia.crearEntityManager();
        tx = null;
        try {
            tx = em.getTransaction();
            tx.begin();

            CuentaPrueba origen = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba destino = em.find(CuentaPrueba.class, idLuis);
            BigDecimal importe = new BigDecimal("100");
            boolean simularFallo = true;

            origen.setSaldo(origen.getSaldo().subtract(importe));
            em.flush();

            if (simularFallo) {
                throw new RuntimeException("Fallo simulado");
            }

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

        // Comprueba que los saldos no han cambiado
        em = GestionPersistencia.crearEntityManager();
        try {
            CuentaPrueba a = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba b = em.find(CuentaPrueba.class, idLuis);
            System.out.println("--- Tras el fallo ---");
            System.out.println("Ana: " + a.getSaldo());
            System.out.println("Luis: " + b.getSaldo());
        } finally {
            em.close();
        }
        GestionPersistencia.cerrar();
    }
}
