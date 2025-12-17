import java.util.*;
import java.util.function.Predicate;

// =================== Étape 1 : Hiérarchie de classes ===================

abstract class Media {
    private String titre;
    private int anneePublication;

    public Media() {
    }

    public Media(String titre, int anneePublication) {
        this.titre = titre;
        this.anneePublication = anneePublication;
    }

    public String getTitre() {
        return titre;
    }

    public int getAnneePublication() {
        return anneePublication;
    }

    public abstract String getDescription();

    // Étape 7 : méthode non abstraite qui utilise le polymorphisme
    public void afficherDetails() {
        System.out.println(toString() + " -> " + getDescription());
    }

    @Override
    public String toString() {
        return titre + " (" + anneePublication + ")";
    }
}

// =================== Interface Empruntable (Étape 7) ===================

interface Empruntable {
    void emprunter();
}

// =================== Classe Livre ===================

class Livre extends Media implements Empruntable {
    private String auteur;
    private int nbPages;

    public Livre(String titre, int anneePublication, String auteur, int nbPages) {
        super(titre, anneePublication);
        this.auteur = auteur;
        this.nbPages = nbPages;
    }

    public String getAuteur() {
        return auteur;
    }

    public int getNbPages() {
        return nbPages;
    }

    @Override
    public String getDescription() {
        return "Livre de " + auteur + ", " + nbPages + " pages.";
    }

    @Override
    public void emprunter() {
        System.out.println("Le livre \"" + getTitre() + "\" a été emprunté.");
    }
}

// =================== Classe CD ===================

class CD extends Media implements Empruntable {
    private String artiste;
    private int duree; // en minutes

    public CD(String titre, int anneePublication, String artiste, int duree) {
        super(titre, anneePublication);
        this.artiste = artiste;
        this.duree = duree;
    }

    public String getArtiste() {
        return artiste;
    }

    public int getDuree() {
        return duree;
    }

    @Override
    public String getDescription() {
        return "CD de " + artiste + ", durée : " + duree + " min.";
    }

    @Override
    public void emprunter() {
        System.out.println("Le CD \"" + getTitre() + "\" a été emprunté.");
    }
}

// =================== Étape 2 : Classe Membre ===================

class Membre {
    private String nom;
    private int id;
    private List<Media> mediasEmpruntes;

    public Membre(String nom, int id) {
        this.nom = nom;
        this.id = id;
        this.mediasEmpruntes = new ArrayList<>();
    }

    public String getNom() {
        return nom;
    }

    public int getId() {
        return id;
    }

    public List<Media> getMediasEmpruntes() {
        return mediasEmpruntes;
    }

    public void emprunterMedia(Media media) {
        mediasEmpruntes.add(media);
        if (media instanceof Empruntable e) {
            e.emprunter();
        }
    }

    @Override
    public String toString() {
        return "Membre {" + nom + ", " + id + "}";
    }

    // Pour que Set<Membre> évite les doublons basés sur l'id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Membre membre)) return false;
        return id == membre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

// =================== Classe de test + méthodes génériques ===================

public class BibliothequeTest {

    // Étape 4.1 : méthode générique afficherListe
    public static <T> void afficherListe(List<T> liste) {
        for (T element : liste) {
            System.out.println(element);
        }
    }

    // Étape 4.2 : méthode générique filtrer
    public static <T> List<T> filtrer(List<T> liste, Predicate<T> critere) {
        List<T> resultat = new ArrayList<>();
        for (T element : liste) {
            if (critere.test(element)) {
                resultat.add(element);
            }
        }
        return resultat;
    }

    // Étape 6.1 : copierCollection
    public static <T> void copierCollection(Collection<T> source, Collection<T> destination) {
        for (T element : source) {
            destination.add(element);
        }
        // ou simplement : destination.addAll(source);
    }

    public static void main(String[] args) {

        // =================== Étape 3 : Collections ===================

        // 1) Tous les médias disponibles
        List<Media> mediasDisponibles = new ArrayList<>();

        // 2) Set de membres (pas de doublons)
        Set<Membre> membres = new HashSet<>();

        // 3) Map : chaque membre -> liste de médias empruntés
        Map<Membre, List<Media>> empruntsParMembre = new HashMap<>();

        // =================== Création de quelques objets ===================

        // Médias
        Media livre1 = new Livre("Clean Code", 2008, "Robert C. Martin", 464);
        Media livre2 = new Livre("Effective Java", 2018, "Joshua Bloch", 416);
        Media livre3 = new Livre("Harry Potter", 2000, "J.K. Rowling", 500);

        Media cd1 = new CD("Random Access Memories", 2013, "Daft Punk", 74);
        Media cd2 = new CD("Thriller", 1982, "Michael Jackson", 42);

        mediasDisponibles.add(livre1);
        mediasDisponibles.add(livre2);
        mediasDisponibles.add(livre3);
        mediasDisponibles.add(cd1);
        mediasDisponibles.add(cd2);

        // Membres
        Membre m1 = new Membre("Alice", 1);
        Membre m2 = new Membre("Bob", 2);
        Membre m3 = new Membre("Antoine", 3);

        membres.add(m1);
        membres.add(m2);
        membres.add(m3);

        // =================== Gestion des emprunts ===================

        // m1 emprunte deux médias
        m1.emprunterMedia(livre1);
        m1.emprunterMedia(cd1);
        empruntsParMembre.put(m1, m1.getMediasEmpruntes());

        // m2 emprunte un livre
        m2.emprunterMedia(livre2);
        empruntsParMembre.put(m2, m2.getMediasEmpruntes());

        // m3 emprunte un CD et un livre
        m3.emprunterMedia(cd2);
        m3.emprunterMedia(livre3);
        empruntsParMembre.put(m3, m3.getMediasEmpruntes());

        System.out.println("=== Liste des médias disponibles ===");
        afficherListe(mediasDisponibles);

        System.out.println("\n=== Liste des membres ===");
        afficherListe(new ArrayList<>(membres));

        // =================== Étape 4 : Méthodes génériques (tests) ===================

        System.out.println("\n=== Médias publiés après 2010 ===");
        List<Media> mediasApres2010 = filtrer(mediasDisponibles, m -> m.getAnneePublication() > 2010);
        afficherListe(mediasApres2010);

        System.out.println("\n=== Membres dont le nom commence par 'A' ===");
        List<Membre> membresCommencantParA = filtrer(new ArrayList<>(membres),
                mem -> mem.getNom().startsWith("A"));
        afficherListe(membresCommencantParA);

        // =================== Étape 5 : Tri & comparateurs ===================

        System.out.println("\n=== Tri des médias par année décroissante puis titre ===");
        List<Media> mediasTries = new ArrayList<>(mediasDisponibles);
        Comparator<Media> mediaComparator =
                Comparator.comparing(Media::getAnneePublication).reversed()
                          .thenComparing(Media::getTitre);
        mediasTries.sort(mediaComparator);
        afficherListe(mediasTries);

        System.out.println("\n=== Tri des livres par auteur puis titre ===");
        List<Livre> livresSeulement = new ArrayList<>();
        for (Media m : mediasDisponibles) {
            if (m instanceof Livre l) {
                livresSeulement.add(l);
            }
        }

        Comparator<Livre> livreComparator =
                Comparator.comparing(Livre::getAuteur)
                          .thenComparing(Livre::getTitre);

        livresSeulement.sort(livreComparator);
        afficherListe(livresSeulement);

        // =================== Étape 6 : Défis avancés ===================

        // 6.2 Médias empruntés sans doublons
        System.out.println("\n=== Médias empruntés (sans doublons) ===");
        Set<Media> mediasEmpruntesSansDoublons = new HashSet<>();
        for (Map.Entry<Membre, List<Media>> entry : empruntsParMembre.entrySet()) {
            mediasEmpruntesSansDoublons.addAll(entry.getValue());
        }
        afficherListe(new ArrayList<>(mediasEmpruntesSansDoublons));

        // 6.3 Filtrage polymorphe : uniquement les livres
        System.out.println("\n=== Filtrage polymorphe : uniquement les livres (via filtrer) ===");
        List<Media> livresFiltrage = filtrer(mediasDisponibles, m -> m instanceof Livre);
        afficherListe(livresFiltrage);

        // 6.1 Test copierCollection
        System.out.println("\n=== Test de copie de collection ===");
        List<Media> copieMedias = new ArrayList<>();
        copierCollection(mediasDisponibles, copieMedias);
        afficherListe(copieMedias);

        // =================== Étape 7 : Polymorphisme avec afficherDetails() ===================

        System.out.println("\n=== Affichage des détails (polymorphisme) ===");
        for (Media m : mediasDisponibles) {
            m.afficherDetails();
        }
    }
}
