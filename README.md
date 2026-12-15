# Pokebyte

Šis ir Java OOP projekts, kurā izveidota pokemonu spēle. Spēlētājs var veidot savu komandu, cīnīties ar citiem treneriem un piedalīties turnīros.

<img src="resources/images/pikachu.png" alt="Pikachu" width="200">

## Programmas iespējas

- Izvēlēties vienu no četriem sākuma pokemoniem un piešķirt tam iesauku.
- Apskatīt komandas pokemonu statistiku un izvēlēties, kurš piedalīsies cīņā.
- Cīnīties ar nejauši izvēlētiem pretiniekiem.
- Izmantot parasto uzbrukumu vai pokemona tipam raksturīgo īpašo uzbrukumu.
- Izvairīties no pretinieka uzbrukuma un atjaunot pokemona veselību.
- Pēc uzvaras pievienot uzvarēto pokemonu savai komandai.
- Paaugstināt pokemonu līmeni un attīstīt tos.
- Uzvarēt trīs cīņās pēc kārtas un iegūt turnīra trofeju.
- Turpināt saglabāto spēli vai sākt jaunu spēli.

## Programmas klases

**Main** - galvenā klase, kurā atrodas programmas izvēlne. Tajā spēlētājs izvēlas pirmo pokemonu un pārvalda savu komandu.

**Pokemon** - abstrakta bāzes klase, kurā glabājas visiem pokemoniem kopīgie atribūti un ir definētas uzbrukuma, izvairīšanās, dziedēšanas un attīstības metodes.

**Electric**, **Water**, **Fire** un **Grass** - apakšklases, kas manto `Pokemon` klasi. Katrai ir savs īpašais uzbrukums, kura efektivitāte ir atkarīga no pretinieka tipa.

**Battle** - klase, kas vada cīņas un turnīrus, nosaka cīņas uzvarētāju un pēc uzvaras paaugstina pokemona līmeni.

**FileHelper** - klase, kas nolasa pokemonu un treneru datus, ielādē attēlus, atskaņo skaņas un saglabā spēles gaitu.

**Utility** - palīgklase, kas veido dialoglodziņus un nejauši izvēlas pretinieka trenera vārdu.

## Datu saglabāšana

Spēles gaita tiek automātiski saglabāta teksta datnē `save.txt` projekta mapē. Tajā glabājas iegūto trofeju skaits un komandas pokemoni tādā secībā, kādā tie atrodas komandā. Katram pokemonam tiek saglabāts nosaukums, iesauka, līmenis, pašreizējais un maksimālais dzīvības punktu skaits, kā arī uzbrukuma spēks.

Palaižot programmu, `FileHelper` klase ielādē saglabātos datus. Ja saglabātas spēles nav, spēlētājs izvēlas savu pirmo pokemonu.

## Programmas palaišana

Projektu var atvērt un palaist Eclipse vidē vai lejupielādēt gatavo programmu no GitHub sadaļas **Releases**.
