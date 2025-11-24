import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// Classe Utilisateur
class Utilisateur {
    private String id;
    private String nom;
    private String telephone;
    private String pin;
    private Compte compte;

    public Utilisateur(String id, String nom, String telephone, String pin) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.pin = pin;
        this.compte = new Compte();
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getTelephone() { return telephone; }
    public Compte getCompte() { return compte; }
    public boolean verifierPin(String pin) { return this.pin.equals(pin); }
}

// Classe Compte
class Compte {
    private double solde;
    private List<Transaction> transactions;

    public Compte() {
        this.solde = 0.0;
        this.transactions = new ArrayList<>();
    }

    public void deposer(double montant, String description) {
        solde += montant;
        transactions.add(new Transaction("Dépôt", montant, description));
        System.out.println("Dépôt de " + montant + " effectué. Nouveau solde : " + solde);
    }

    public void retirer(double montant, String description) {
        if (solde >= montant) {
            solde -= montant;
            transactions.add(new Transaction("Retrait", montant, description));
            System.out.println("Retrait de " + montant + " effectué. Nouveau solde : " + solde);
        } else {
            System.out.println("Solde insuffisant.");
        }
    }

    public void transferer(Compte destinataire, double montant, String description) {
        if (solde >= montant) {
            this.retirer(montant, "Transfert vers " + description);
            destinataire.deposer(montant, "Réception de " + description);
            System.out.println("Transfert de " + montant + " effectué.");
        }
    }

    public double getSolde() { return solde; }
    public List<Transaction> getTransactions() { return transactions; }
}

// Classe Transaction
class Transaction {
    private String type;
    private double montant;
    private String description;

    public Transaction(String type, double montant, String description) {
        this.type = type;
        this.montant = montant;
        this.description = description;
    }

    public String getDetails() {
        return type + ": " + montant + " - " + description;
    }
}

// Classe Livre
class Livre {
    private String idLivre;
    private String titre;
    private String auteur;
    private boolean disponible;
    private double prixReservation;

    public Livre(String idLivre, String titre, String auteur, double prixReservation) {
        this.idLivre = idLivre;
        this.titre = titre;
        this.auteur = auteur;
        this.disponible = true;
        this.prixReservation = prixReservation;
    }

    public String getIdLivre() { return idLivre; }
    public String getTitre() { return titre; }
    public String getAuteur() { return auteur; }
    public boolean isDisponible() { return disponible; }
    public double getPrixReservation() { return prixReservation; }
    public void reserver() { this.disponible = false; }
    public void liberer() { this.disponible = true; }

    @Override
    public String toString() {
        return "Livre ID: " + idLivre + ", Titre: " + titre + ", Auteur: " + auteur + ", Disponible: " + (disponible ? "Oui" : "Non") + ", Prix Réservation: " + prixReservation;
    }
}

// Classe Reservation
class Reservation {
    private Utilisateur utilisateur;
    private Livre livre;
    private boolean payee;

    public Reservation(Utilisateur utilisateur, Livre livre) {
        this.utilisateur = utilisateur;
        this.livre = livre;
        this.payee = false;
    }

    public Utilisateur getUtilisateur() { return utilisateur; }
    public Livre getLivre() { return livre; }
    public boolean isPayee() { return payee; }
    public void payer() { this.payee = true; }
}

// Classe ServiceM pesa
class ServiceM pesa {
    private List<Utilisateur> utilisateurs;
    private List<Livre> catalogueLivres;
    private List<Reservation> reservations;
    private Scanner scanner;

    public ServiceM pesa() {
        utilisateurs = new ArrayList<>();
        catalogueLivres = new ArrayList<>();
        reservations = new ArrayList<>();
        scanner = new Scanner(System.in);
        // Initialiser quelques livres
        catalogueLivres.add(new Livre("L1", "Java Programming", "John Doe", 500));
        catalogueLivres.add(new Livre("L2", "Mobile Development", "Jane Smith", 700));
    }

    // Inscription Utilisateur
    public void inscrireUtilisateur() {
        System.out.print("ID Utilisateur: ");
        String id = scanner.nextLine();
        System.out.print("Nom: ");
        String nom = scanner.nextLine();
        System.out.print("Téléphone: ");
        String telephone = scanner.nextLine();
        System.out.print("PIN: ");
        String pin = scanner.nextLine();
        Utilisateur u = new Utilisateur(id, nom, telephone, pin);
        utilisateurs.add(u);
        System.out.println("Utilisateur inscrit.");
    }

    // Consulter Catalogue Livres
    public void consulterCatalogue() {
        System.out.println("Catalogue des Livres:");
        for (Livre livre : catalogueLivres) {
            System.out.println(livre);
        }
    }

    // Réserver un Livre
    public void reserverLivre(Utilisateur utilisateur) {
        System.out.println("Catalogue des Livres Disponibles:");
        List<Livre> livresDispo = new ArrayList<>();
        for (Livre livre : catalogueLivres) {
            if (livre.isDisponible()) {
                System.out.println(livre);
                livresDispo.add(livre);
            }
        }
        if (livresDispo.isEmpty()) {
            System.out.println("Aucun livre disponible.");
            return;
        }
        System.out.print("Entrez l'ID du livre à réserver: ");
        String idLivre = scanner.nextLine();
        Livre livreChoisi = null;
        for (Livre livre : livresDispo) {
            if (livre.getIdLivre().equals(idLivre)) {
                livreChoisi = livre;
                break;
            }
        }
        if (livreChoisi != null) {
            if (utilisateur.getCompte().getSolde() >= livreChoisi.getPrixReservation()) {
                System.out.print("Confirmez la réservation de '" + livreChoisi.getTitre() + "' (Prix: " + livreChoisi.getPrixReservation() + "). Entrez 'oui' pour confirmer: ");
                String confirmation = scanner.nextLine();
                if (confirmation.equalsIgnoreCase("oui")) {
                    utilisateur.getCompte().retirer(livreChoisi.getPrixReservation(), "Réservation de " + livreChoisi.getTitre());
                    livreChoisi.reserver();
                    Reservation reservation = new Reservation(utilisateur, livreChoisi);
                    reservation.payer();
                    reservations.add(reservation);
                    System.out.println("Livre réservé avec succès.");
                } else {
                    System.out.println("Réservation annulée.");
                }
            } else {
                System.out.println("Solde insuffisant pour réserver ce livre.");
            }
        } else {
            System.out.println("Livre introuvable ou non disponible.");
        }
    }

    // Authentifier Utilisateur
    public Utilisateur authentifier() {
        System.out.print("Téléphone: ");
        String telephone = scanner.nextLine();
        System.out.print("PIN: ");
        String pin = scanner.nextLine();
        for (Utilisateur u : utilisateurs) {
            if (u.getTelephone().equals(telephone) && u.verifierPin(pin)) {
                return u;
            }
        }
        System.out.println("Authentification échouée.");
        return null;
    }

    // Afficher Menu
    public void afficherMenu(Utilisateur utilisateur) {
        while (true) {
            System.out.println("\nMenu - " + utilisateur.getNom());
            System.out.println("1. Consulter Catalogue Livres");
            System.out.println("2. Réserver un Livre");
            System.out.println("3. Dépôt d'Argent");
            System.out.println("4. Retrait d'Argent");
            System.out.println("5. Transfert d'Argent");
            System.out.println("6. Consulter Solde");
            System.out.println("7. Quitter");
            System.out.print("Choix: ");
            int choix =