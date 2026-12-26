package com.example.projetmobile.util;

import com.example.projetmobile.model.KbItem;
import com.example.projetmobile.model.Organisation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DummyDataRepository {

    public static List<KbItem> getKbItems() {
        List<KbItem> list = new ArrayList<>();

        list.add(new KbItem(
                "KB-0001",
                "Comprendre le cancer du sein et le diagnostic précoce",
                "Dépistage & Généralités",
                "Le cancer du sein est le cancer le plus fréquent chez la femme. Un dépistage précoce (mammographie, examen clinique annuel et autopalpation) permet d'augmenter considérablement les chances de guérison complète.",
                "French",
                "Clinique",
                "Guide clinique OMS & Ministère de la Santé",
                "High",
                "Clinically approved",
                "2024-01-15"
        ));

        list.add(new KbItem(
                "KB-0002",
                "Gestion de la fatigue pendant la chimiothérapie",
                "Traitements & Effets secondaires",
                "La fatigue est un effet secondaire fréquent de la chimiothérapie. Il est recommandé de maintenir une activité physique modérée (marche légère 20 min/jour), de bien s'hydrater et d'adapter son rythme de sommeil.",
                "French",
                "Guide clinique",
                "Association Tunisienne d'Oncologie",
                "High",
                "Clinically approved",
                "2024-02-01"
        ));

        list.add(new KbItem(
                "KB-0003",
                "Chute des cheveux (Alopécie) et prothèses capillaires",
                "Bien-être & Image de soi",
                "La perte temporaire des cheveux touche certains traitements de chimiothérapie. Des solutions existent : foulards, turbans et prothèses capillaires. La repousse débute généralement quelques semaines après la fin des cycles.",
                "French",
                "Guide patient",
                "CHIFAA Support Group",
                "Moderate",
                "Clinically approved",
                "2024-02-10"
        ));

        list.add(new KbItem(
                "KB-0004",
                "Alimentation et nutrition adaptée pendant le parcours",
                "Nutrition & Hygiène de vie",
                "Adopter une alimentation équilibrée riche en protéines et vitamines aide le corps à mieux tolérer les traitements. En cas de nausées, privilégier plusieurs petits repas fractionnés et éviter les aliments trop gras ou très épicés.",
                "French",
                "Nutrition",
                "Société Tunisienne de Nutrition",
                "Moderate",
                "Clinically approved",
                "2024-03-01"
        ));

        list.add(new KbItem(
                "KB-0005",
                "Préservation de la fertilité et désir de grossesse",
                "Fertilité",
                "Certains traitements d'oncologie peuvent impacter la fertilité. Il est important d'en discuter avec son équipe soignante dès la confirmation du diagnostic pour explorer les options de préservation (cryopérservation d'ovocytes/embryons).",
                "French",
                "Fertilité & Santé reproductive",
                "Unité de Médecine de la Reproduction",
                "High",
                "Clinically approved",
                "2024-03-15"
        ));

        list.add(new KbItem(
                "KB-0006",
                "معلومات حول سرطان الثدي وضرورة الكشف المبكر",
                "Dépistage & Généralités",
                "الكشف المبكر عن سرطان الثدي بواسطة الماموغرام والفحص الطبي الدوري يرفع نسبة الشفاء إلى أكثر من 90%. لا تترددي في استشارة الطبيب في حال ملاحظة أي تغيير.",
                "MSA",
                "Clinique",
                "وزارة الصحة - التوعية المبكرة",
                "High",
                "Clinically approved",
                "2024-01-20"
        ));

        list.add(new KbItem(
                "KB-0007",
                "النظام الغذائي والتغذية السليمة أثناء العلاج",
                "Nutrition & Hygiène de vie",
                "التغذية المتوازنة والمشروبات الدفيئة تساعد الجسم على تحمل العلاج الكيميائي. ينصح بتقسيم الوجبات وتجنب الأطعمة الدسمة.",
                "MSA",
                "Guide patient",
                "المعهد الوطني لسرطان الثدي",
                "Moderate",
                "Clinically approved",
                "2024-02-25"
        ));

        return list;
    }

    public static List<Organisation> getOrganisations() {
        List<Organisation> list = new ArrayList<>();

        list.add(new Organisation(
                "ORG-001",
                "Institut Salah Azaïez d'Oncologie",
                "Oncologie",
                "TN-11", // Tunis
                "+216 71 570 000",
                "Boulevard du 9 Avril 1938, Bab Saadoun, Tunis",
                "Covered by CNAM",
                "2024-01-10",
                Arrays.asList("French", "Darija", "MSA")
        ));

        list.add(new Organisation(
                "ORG-002",
                "Association Tunisienne d'Assistance aux Malades du Cancer",
                "Pairs / Soutien",
                "TN-11", // Tunis
                "+216 71 842 500",
                "Rue El Menzah VI, Tunis",
                "Free",
                "2024-02-01",
                Arrays.asList("French", "Darija")
        ));

        list.add(new Organisation(
                "ORG-003",
                "Centre Mère-Enfant et Oncologie Sousse",
                "Oncologie",
                "TN-51", // Sousse
                "+216 73 221 400",
                "Avenue Léopold Senghor, Sousse",
                "Covered by CNAM",
                "2024-01-18",
                Arrays.asList("French", "Darija", "MSA")
        ));

        list.add(new Organisation(
                "ORG-004",
                "Service d'Accompagnement Psychologique et Prothèses",
                "Psychologique",
                "TN-31", // Ariana
                "+216 71 700 890",
                "Avenue Habib Bourguiba, Ariana",
                "Free",
                "2024-03-05",
                Arrays.asList("French", "Darija")
        ));

        list.add(new Organisation(
                "ORG-005",
                "Centre Régional de Cancérologie Sfax",
                "Oncologie",
                "TN-61", // Sfax
                "+216 74 245 111",
                "Route de El Ain, Sfax",
                "Covered by CNAM",
                "2024-02-20",
                Arrays.asList("French", "Darija", "MSA")
        ));

        list.add(new Organisation(
                "ORG-006",
                "Caisse Nationale d'Assurance Maladie (CNAM - Prise en charge AP1)",
                "Aide CNAM",
                "TN-11", // Tunis
                "+216 71 108 000",
                "12 Rue Abou Kacem Chebbi, Tunis",
                "Free",
                "2024-01-05",
                Arrays.asList("French", "Darija", "MSA")
        ));

        return list;
    }

    public static List<String> getDistressKeywords() {
        return Arrays.asList(
                "détresse", "suicide", "peur intense", "souffrance extrême",
                "seule", "abandonner", "j'en peux plus", "مريض جيدا", "يأس",
                "تعبت من الحياة", "حزن شديد"
        );
    }
}
