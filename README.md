DrawCan Programming Language & Interpreter
DrawCan, BIL206 Programlama Dillerinin Prensipleri dersi için geliştirilmiş bir Domain Specific Language (DSL) ve yorumlayıcı (interpreter) projesidir. Bu projenin amacı, temel programlama mantığını (değişkenler, döngüler, fonksiyonlar) Turtle Graphics (Kaplumbağa Grafikleri) mimarisiyle görselleştirmektir.

Dilimin Özellikleri

Sözdizimi (Syntax): C ve Java dillerinden esinlenilmiş sade bir yapı.
Değişkenler: dc anahtar kelimesi ile değişken tanımlama ve çalışma zamanında değer güncelleme.
Kontrol Yapıları: Mantıksal operatörler içeren if-else koşul blokları ve while döngüleri.
Fonksiyonlar: Parametre alabilen ve tekrar kullanılabilen function blokları.
Çizim Komutları: FD (İleri), BK (Geri), RT (Sağa Dön), LT (Sola Dön), COLOR (Renk Değiştir), WAIT (Bekle).
Hata Yönetimi: Eksik noktalı virgül (;) veya hatalı parantez dizilimlerinde anlamlı "Syntax Error" fırlatma özelliği

program      ::= declaration* EOF ;
declaration  ::= funcDecl | varDecl | statement ;
funcDecl     ::= "function" IDENTIFIER "(" parameters? ")" block ;
varDecl      ::= "dc" IDENTIFIER ( "=" expression )? ";" ;
statement    ::= exprStmt | ifStmt | whileStmt | block | turtleStmt ;

block        ::= "{" statement* "}" ;
ifStmt       ::= "if" "(" expression ")" statement ( "else" statement )? ;
whileStmt    ::= "while" "(" expression ")" statement ;
exprStmt     ::= expression ";" ;

turtleStmt   ::= "FD" expression ";" 
               | "BK" expression ";" 
               | "RT" expression ";" 
               | "LT" expression ";"
               | "COLOR" STRING ";"
               | "WAIT" expression ";"
               | "PENUP" ";" 
               | "PENDOWN" ";" ;

expression   ::= assignment ;
assignment   ::= IDENTIFIER "=" assignment | equality ;
equality     ::= comparison ( ( "==" | "!=" ) comparison )* ;
comparison   ::= term ( ( ">" | ">=" | "<" | "<=" ) term )* ;
term         ::= factor ( ( "-" | "+" ) factor )* ;
factor       ::= unary ( ( "/" | "*" ) unary )* ;
unary        ::= ( "!" | "-" ) unary | primary ;
primary      ::= NUMBER | STRING | "true" | "false" | IDENTIFIER | "(" expression ")" | call ;
call         ::= IDENTIFIER "(" arguments? ")" ;

Yorumlayıcı 4 temel modülden oluşmaktadır:

Lexer: Kaynak kodu okuyarak anlamlı Token'lara dönüştürür.

Parser: Token'ları EBNF kurallarına göre kontrol edip Soyut Sözdizim Ağacı (AST) oluşturur.

Evaluator: AST'yi yukarıdan aşağıya dolaşarak komutları çalıştırır.

Environment: Değişkenleri ve fonksiyonları çalışma zamanında bellekte tutar.


Kurulum ve Çalıştırma

Projem Java ile geliştirilmiştir. Derlemek ve çalıştırmak için terminalde şu adımları  yapabiliriz:
Kök dizindeyken projeyi derleyin:
 İlk olara javac src/*.java yaparak src dosyalarındakini derleme
Yorumlayıcıyı yazdığımız kodlarla çalıştırmak için şunu yapabiliriz örnek için
java src.Main examples/cicek.dc

Örnek Dosyalar (/examples)
Projenin yeteneklerini test etmek için 3 farklı örnek hazırlanmıştır:

eskenar.dc: Temel döngü mantığı ve parametreli fonksiyon ile üçgen çizimi.

halka.dc=Olimpiyat halkalarının yanyana ve iç ice geçmiş halinin çizimi

cicek.dc: Karmaşık fonksiyonların döngü içinde kullanılmasıyla oluşturulan çiçek motifi.

Geliştirici
Adı Soyadı:  Hüseyin Can Ünler
Bölüm: Bilgisayar Mühendisliği, 2. Sınıf