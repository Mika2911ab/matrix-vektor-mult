# Matrix-Vektor-Multiplikation für implizite Matrizen mit Scala und Spark

Dieses Repository enthält den Quellcode meiner **Bachelorarbeit** an der Johannes Gutenberg-Universität Mainz  
mit dem Titel:

> **"Matrix-Vektor-Multiplikation für implizite Matrizen mit Scala und Spark"**  
> *(Mikael Alves Brito, 09. April 2025)*

## 📖 Überblick

Ziel des Projekts ist die Entwicklung einer **speicher- und laufzeiteffizienten Matrix-Vektor-Multiplikation**,  
bei der die Matrix **implizit durch eine Funktion beschrieben** wird, anstatt sie vollständig im Speicher zu halten.  
Die Implementierung ist in **Scala** geschrieben und nutzt **Apache Spark**, um die Berechnung auf mehrere  
Knoten zu verteilen.

Diese Technik wird im Rahmen der **lokalen Protein-Elektrostatik** eingesetzt, wo sehr große, dichtbesetzte  
Gleichungssysteme gelöst werden müssen. Die entwickelte Implementierung wurde an den **TFOCS-Solver** angebunden  
und mit der Referenzimplementierung **NESSie** verglichen.

## 📊 Ergebnisse

- Die Spark-Implementierung liefert **korrekte Ergebnisse**, die mit NESSie übereinstimmen.
- Die Laufzeit war in den Tests jedoch länger als bei NESSie, hauptsächlich wegen:
    - Overhead durch verteilte Berechnung in lokaler Umgebung
    - Ineffizienz bestimmter mathematischer Funktionen in Scala
- Potenzial für Verbesserungen besteht durch Optimierung der Interaktionsfunktionen  
  und den Einsatz effizienterer Solver.

## 📚 Weitere Informationen

Alle Details, theoretische Grundlagen und Messergebnisse sind in meiner  
**[Bachelorarbeit (PDF)](Thesis_AlvesBrito.pdf)** dokumentiert.


