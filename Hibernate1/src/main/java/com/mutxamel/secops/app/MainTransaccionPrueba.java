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

        // PARTE B: crear las cuentas iniciales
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

        // PARTE C: transferencia correcta
        em = GestionPersistencia.crearEntityManager();
        tx = null;
        try {
            tx = em.getTransaction();
            tx.begin();

            CuentaPrueba origen = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba destino = em.find(CuentaPrueba.class, idLuis);
            BigDecimal importe = new BigDecimal("100");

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

        // Comprobación con otro EntityManager
        em = GestionPersistencia.crearEntityManager();
        try {
            CuentaPrueba a = em.find(CuentaPrueba.class, idAna);
            CuentaPrueba b = em.find(CuentaPrueba.class, idLuis);
            System.out.println("Ana: " + a.getSaldo());
            System.out.println("Luis: " + b.getSaldo());
        } finally {
            em.close();
        }

        GestionPersistencia.cerrar();
    }
}