import java.io.File;
import java.util.*;
import java.util.stream.*;
import org.semanticweb.HermiT.ReasonerFactory;
import org.semanticweb.owlapi.apibinding.OWLManager;
import org.semanticweb.owlapi.model.*;
import org.semanticweb.owlapi.reasoner.*;

/** Evaluates CQ1-CQ14 on the restaurant-menu ontology with HermiT. */
public class CQEval {
    static final String NS = "http://example.org/restaurant-menu#";
    static OWLDataFactory df = OWLManager.getOWLDataFactory();
    static OWLClass c(String n) { return df.getOWLClass(IRI.create(NS + n)); }
    static OWLObjectProperty p(String n) { return df.getOWLObjectProperty(IRI.create(NS + n)); }
    static OWLNamedIndividual i(String n) { return df.getOWLNamedIndividual(IRI.create(NS + n)); }
    static String nm(OWLNamedIndividual x) { return x.getIRI().getShortForm(); }

    /** Query expressions; CQ8 is handled separately as a property query. */
    static LinkedHashMap<String, OWLClassExpression> queries() {
        LinkedHashMap<String, OWLClassExpression> q = new LinkedHashMap<>();
        OWLObjectProperty hasI = p("hasIngredient"), hasD = p("hasDirectIngredient"), offers = p("OffersDish");
        q.put("CQ1", c("DishWithMilkIngredient"));
        q.put("CQ2", c("DishWithAnimalIngredient"));
        q.put("CQ3", c("VeganDish"));
        q.put("CQ4", c("CheeseDish"));
        q.put("CQ5", df.getOWLObjectIntersectionOf(c("Dish"),
                df.getOWLObjectSomeValuesFrom(hasD, df.getOWLObjectSomeValuesFrom(hasI, c("MilkDerivedIngredient")))));
        q.put("CQ6", c("MenuWithVeganOption"));
        q.put("CQ7", c("AnimalIngredientStarter"));
        q.put("CQ9", c("ThreeCourseMenu"));
        q.put("CQ10", c("MeatAndVegetableDish"));
        q.put("CQ11", c("ThreeIngredientDish"));
        q.put("CQ12", c("VegetarianDish"));
        q.put("CQ13", c("DairyOrEggDish"));
        q.put("CQ14", c("TomatoDish"));
        return q;
    }

    static SortedSet<String> inst(OWLReasoner r, OWLClassExpression ce) {
        return r.getInstances(ce, false).getFlattened().stream().map(CQEval::nm).collect(Collectors.toCollection(TreeSet::new));
    }

    /** CQ8: unordered pairs of distinct dishes related by SharesIngredientsWith. */
    static SortedSet<String> cq8(OWLReasoner r) {
        Set<OWLNamedIndividual> dishes = r.getInstances(c("Dish"), false).getFlattened();
        SortedSet<String> out = new TreeSet<>();
        for (OWLNamedIndividual d : dishes)
            for (OWLNamedIndividual e : r.getObjectPropertyValues(d, p("SharesIngredientsWith")).getFlattened())
                if (!d.equals(e) && dishes.contains(e)) {
                    String a = nm(d), b = nm(e);
                    out.add(a.compareTo(b) < 0 ? a + "|" + b : b + "|" + a);
                }
        return out;
    }

    static LinkedHashMap<String, SortedSet<String>> answerAll(OWLReasoner r) {
        LinkedHashMap<String, SortedSet<String>> res = new LinkedHashMap<>();
        LinkedHashMap<String, OWLClassExpression> q = queries();
        for (int k = 1; k <= 14; k++) {
            String id = "CQ" + k;
            res.put(id, k == 8 ? cq8(r) : inst(r, q.get(id)));
        }
        return res;
    }

    static OWLOntology load(OWLOntologyManager m, String path) throws Exception {
        return m.loadOntologyFromOntologyDocument(new File(path));
    }

    static OWLReasoner reasoner(OWLOntology o) { return new ReasonerFactory().createReasoner(o); }

    static void precompute(OWLReasoner r) {
        r.precomputeInferences(InferenceType.CLASS_HIERARCHY, InferenceType.CLASS_ASSERTIONS,
                InferenceType.OBJECT_PROPERTY_HIERARCHY, InferenceType.OBJECT_PROPERTY_ASSERTIONS);
    }

    static double ms(long t0) { return (System.nanoTime() - t0) / 1e6; }

    // ---------------------------------------------------------------- modes
    /** Full KB: consistency, coherence, all answers, and per-phase timings. */
    static void full(String path, int reps) throws Exception {
        for (int rep = 0; rep < reps; rep++) {
            OWLOntologyManager m = OWLManager.createOWLOntologyManager();
            long t = System.nanoTime();
            OWLOntology o = load(m, path);
            double tLoad = ms(t);
            t = System.nanoTime();
            OWLReasoner r = reasoner(o);
            boolean cons = r.isConsistent();
            double tCons = ms(t);
            t = System.nanoTime();
            precompute(r);
            double tClass = ms(t);
            t = System.nanoTime();
            LinkedHashMap<String, SortedSet<String>> ans = answerAll(r);
            double tQuery = ms(t);
            System.out.printf("TIMING rep=%d load=%.1f consistency=%.1f classify=%.1f queries=%.1f%n", rep, tLoad, tCons, tClass, tQuery);
            if (rep == 0) {
                System.out.println("METRICS axioms=" + o.getAxiomCount() + " logical=" + o.getLogicalAxiomCount()
                        + " classes=" + o.getClassesInSignature().size() + " objprops=" + o.getObjectPropertiesInSignature().size()
                        + " individuals=" + o.getIndividualsInSignature().size()
                        + " abox=" + o.getABoxAxioms(org.semanticweb.owlapi.model.parameters.Imports.EXCLUDED).size()
                        + " tbox=" + o.getTBoxAxioms(org.semanticweb.owlapi.model.parameters.Imports.EXCLUDED).size()
                        + " rbox=" + o.getRBoxAxioms(org.semanticweb.owlapi.model.parameters.Imports.EXCLUDED).size());
                System.out.println("CONSISTENT " + cons);
                Set<OWLClass> unsat = r.getUnsatisfiableClasses().getEntitiesMinusBottom();
                System.out.println("UNSATISFIABLE " + unsat);
                for (var e : ans.entrySet()) System.out.println("ANSWER " + e.getKey() + " " + e.getValue());
            }
            r.dispose();
        }
    }

    /** Isolated fixtures: TBox/RBox + forward ABox closure of seed individuals. */
    static OWLOntology fixture(OWLOntologyManager m, OWLOntology src, Collection<String> seeds) throws Exception {
        OWLOntology f = m.createOntology();
        Set<OWLAxiom> ax = new HashSet<>();
        for (OWLAxiom a : src.getAxioms())
            if (!(a.isOfType(AxiomType.ABoxAxiomTypes) || a.isOfType(AxiomType.DECLARATION, AxiomType.ANNOTATION_ASSERTION)))
                ax.add(a);
        Deque<OWLNamedIndividual> todo = new ArrayDeque<>();
        Set<OWLNamedIndividual> seen = new HashSet<>();
        for (String s : seeds) todo.add(i(s));
        while (!todo.isEmpty()) {
            OWLNamedIndividual x = todo.pop();
            if (!seen.add(x)) continue;
            ax.addAll(src.getClassAssertionAxioms(x));
            for (OWLObjectPropertyAssertionAxiom a : src.getObjectPropertyAssertionAxioms(x)) {
                ax.add(a);
                if (a.getObject().isNamed()) todo.add(a.getObject().asOWLNamedIndividual());
            }
        }
        // Distinctness restricted to the fixture's individuals (needed for CQ11 counting).
        if (seen.size() > 1) ax.add(df.getOWLDifferentIndividualsAxiom(seen));
        m.addAxioms(f, ax.stream());
        System.out.println("  fixture individuals=" + seen.stream().map(CQEval::nm).sorted().collect(Collectors.toList()));
        return f;
    }

    static void fixtures(String path) throws Exception {
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology src = load(m, path);
        String[][] spec = {
            {"CQ1", "Mashed_potatoes"}, {"CQ2", "Tomato_soup"}, {"CQ3", "Tomato_salad"}, {"CQ4", "Cheese_sandwich"},
            {"CQ5", "Mushroom_pasta"}, {"CQ6", "Example_lunch_menu"}, {"CQ7", "Tomato_soup"},
            {"CQ8", "Cheese_sandwich,Cheese_omelette"}, {"CQ9", "Example_dinner_menu"}, {"CQ10", "Chicken_salad"},
            {"CQ11", "Tomato_salad"}, {"CQ12", "Tomato_salad"}, {"CQ13", "Cheese_omelette"},
            {"CQ14", "Tomato_salad,Chicken_salad"}};
        for (String[] s : spec) {
            System.out.println("FIXTURE " + s[0] + " seeds=" + s[1]);
            OWLOntology f = fixture(m, src, Arrays.asList(s[1].split(",")));
            OWLReasoner r = reasoner(f);
            boolean cons = r.isConsistent();
            int k = Integer.parseInt(s[0].substring(2));
            SortedSet<String> a = k == 8 ? cq8(r) : inst(r, queries().get(s[0]));
            System.out.println("FIXRESULT " + s[0] + " consistent=" + cons + " answer=" + a);
            r.dispose();
            m.removeOntology(f);
        }
    }

    /** Deliberately contradictory data, each tested on a separate copy of the KB. */
    static void contradictions(String path) throws Exception {
        Map<String, OWLAxiom> bad = new LinkedHashMap<>();
        bad.put("T1 Butter asserted VeganCompatibleIngredient (disjoint with AnimalDerivedIngredient)",
                df.getOWLClassAssertionAxiom(c("VeganCompatibleIngredient"), i("Butter")));
        bad.put("T2 Tomato_salad gets Cream as direct ingredient (violates closure axiom)",
                df.getOWLObjectPropertyAssertionAxiom(p("hasDirectIngredient"), i("Tomato_salad"), i("Cream")));
        bad.put("T3 Example_lunch_menu asserted to be a Dish (Menu/Dish/Ingredient disjoint)",
                df.getOWLClassAssertionAxiom(c("Dish"), i("Example_lunch_menu")));
        bad.put("T4 Tomato_salad asserted NOT VeganDish",
                df.getOWLClassAssertionAxiom(df.getOWLObjectComplementOf(c("VeganDish")), i("Tomato_salad")));
        for (var e : bad.entrySet()) {
            OWLOntologyManager m = OWLManager.createOWLOntologyManager();
            OWLOntology o = load(m, path);
            m.addAxiom(o, e.getValue());
            OWLReasoner r = reasoner(o);
            System.out.println("CONTRA " + e.getKey() + " -> consistent=" + r.isConsistent());
            r.dispose();
        }
    }

    /** Open-world check: absence of an answer vs. an entailed negative answer. */
    static void openWorld(String path) throws Exception {
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = load(m, path);
        OWLReasoner r = reasoner(o);
        String[] dishes = {"Tomato_salad", "Tomato_soup", "Mashed_potatoes", "Cheese_omelette", "Vanilla_pudding", "Chicken_salad"};
        report("original KB", r, dishes);
        r.dispose();
        // Remove the closure axiom of Tomato_salad.
        Set<OWLClassAssertionAxiom> closure = o.getClassAssertionAxioms(i("Tomato_salad")).stream()
                .filter(a -> a.getClassExpression().isAnonymous()).collect(Collectors.toSet());
        m.removeAxioms(o, closure.stream());
        r = reasoner(o);
        report("without Tomato_salad closure", r, new String[]{"Tomato_salad"});
        System.out.println("OWA VeganDish instances without closure: " + inst(r, c("VeganDish")));
        System.out.println("OWA MenuWithVeganOption without closure: " + inst(r, c("MenuWithVeganOption")));
        r.dispose();
    }

    static void report(String label, OWLReasoner r, String[] dishes) {
        for (String cls : new String[]{"VeganDish", "VegetarianDish"})
            for (String d : dishes) {
                boolean pos = r.isEntailed(df.getOWLClassAssertionAxiom(c(cls), i(d)));
                boolean neg = r.isEntailed(df.getOWLClassAssertionAxiom(df.getOWLObjectComplementOf(c(cls)), i(d)));
                System.out.println("OWA [" + label + "] " + d + " " + cls + ": entailed=" + pos + " negationEntailed=" + neg);
            }
    }

    /** Add closure axioms to four dairy dishes and check vegetarian/vegan entailments. */
    static void closure(String path) throws Exception {
        OWLOntologyManager m = OWLManager.createOWLOntologyManager();
        OWLOntology o = load(m, path);
        String[][] dishes = {{"Tomato_soup", "Tomato", "Cream", "Salt", "Onion"},
            {"Mashed_potatoes", "Butter", "Potato", "Salt"}, {"Cheese_omelette", "Egg", "Cheddar"},
            {"Vanilla_pudding", "Cows_milk", "Sugar"}};
        for (String[] d : dishes) {
            Set<OWLNamedIndividual> ings = new HashSet<>();
            for (int k = 1; k < d.length; k++) ings.add(i(d[k]));
            m.addAxiom(o, df.getOWLClassAssertionAxiom(df.getOWLObjectAllValuesFrom(p("hasIngredient"),
                    df.getOWLObjectOneOf(ings)), i(d[0])));
        }
        OWLReasoner r = reasoner(o);
        System.out.println("CLOSURE consistent=" + r.isConsistent());
        String[] names = {"Tomato_soup", "Mashed_potatoes", "Cheese_omelette", "Vanilla_pudding"};
        report("closure on 4 dairy dishes", r, names);
        System.out.println("CLOSURE VegetarianDish=" + inst(r, c("VegetarianDish")));
        System.out.println("CLOSURE Cream and (Meat or Seafood) satisfiable=" + r.isSatisfiable(
                df.getOWLObjectIntersectionOf(df.getOWLObjectOneOf(i("Cream")),
                        df.getOWLObjectUnionOf(c("Meat"), c("Seafood")))));
        r.dispose();
    }

    public static void main(String[] a) throws Exception {
        switch (a[0]) {
            case "full" -> full(a[1], Integer.parseInt(a[2]));
            case "fixtures" -> fixtures(a[1]);
            case "contra" -> contradictions(a[1]);
            case "owa" -> openWorld(a[1]);
            case "closure" -> closure(a[1]);
        }
    }
}
