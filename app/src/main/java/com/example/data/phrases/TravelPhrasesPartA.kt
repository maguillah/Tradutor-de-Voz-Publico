package com.example.data.phrases

import com.example.data.model.TravelCategory
import com.example.data.model.TravelPhraseItem

internal val travelPhrasesPartA: List<TravelPhraseItem> = listOf(
    // CUMPRIMENTO
    TravelPhraseItem(
        id = "greet_1",
        category = TravelCategory.GREETING,
        portuguese = "Oi, bom dia! Tudo bem?",
        translations = mapOf(
            "pt" to "Oi, bom dia! Tudo bem?",
            "en" to "Hi, good morning! How are you?",
            "es" to "¡Hola, buenos días! ¿Cómo estás?",
            "fr" to "Salut, bonjour ! Comment allez-vous ?",
            "it" to "Ciao, buongiorno! Come stai?",
            "de" to "Hallo, guten Morgen! Wie geht es Ihnen?",
            "ja" to "こんにちは、おはようございます。お元気ですか？",
            "ko" to "안녕하세요, 좋은 아침입니다! 잘 지내세요?",
            "zh" to "你好，早上好！你还好吗？",
            "ar" to "مرحباً، صباح الخير! كيف حالك؟",
            "ru" to "Привет, доброе утро! Как дела?",
            "nl" to "Hoi, goedemorgen! Hoe gaat het?",
            "tr" to "Merhaba, günaydın! Nasılsınız?",
            "hi" to "नमस्ते, सुप्रभात! आप कैसे हैं?",
            "pl" to "Cześć, dzień dobry! Jak się masz?",
            "sv" to "Hej, god morgon! Hur mår du?"
        )
    ),
    TravelPhraseItem(
        id = "greet_2",
        category = TravelCategory.GREETING,
        portuguese = "Muito obrigado pela ajuda!",
        translations = mapOf(
            "pt" to "Muito obrigado pela ajuda!",
            "en" to "Thank you very much for your help!",
            "es" to "¡Muchas gracias por tu ayuda!",
            "fr" to "Merci beaucoup pour votre aide !",
            "it" to "Grazie mille per l'aiuto!",
            "de" to "Vielen Dank für Ihre Hilfe!",
            "ja" to "助けてくれて本当にありがとうございます！",
            "ko" to "도와주셔서 정말 감사합니다!",
            "zh" to "非常感谢你的帮助！",
            "ar" to "شكراً جزيلاً على مساعدتك!",
            "ru" to "Большое спасибо за помощь!",
            "nl" to "Heel erg bedankt voor uw hulp!",
            "tr" to "Yardımınız için çok teşekkür ederim!",
            "hi" to "आपकी मदद के लिए बहुत धन्यवाद!",
            "pl" to "Bardzo dziękuję za pomoc!",
            "sv" to "Tack så mycket för hjälpen!"
        )
    ),
    TravelPhraseItem(
        id = "greet_3",
        category = TravelCategory.GREETING,
        portuguese = "Com licença, você fala português?",
        translations = mapOf(
            "pt" to "Com licença, você fala português?",
            "en" to "Excuse me, do you speak Portuguese?",
            "es" to "Disculpe, ¿habla portugués?",
            "fr" to "Excusez-moi, parlez-vous portugais ?",
            "it" to "Scusi, parla portoghese?",
            "de" to "Entschuldigung, sprechen Sie Portugiesisch?",
            "ja" to "すみません、ポルトガル語を話せますか？",
            "ko" to "실례지만 포르투갈어를 하실 수 있나요?",
            "zh" to "打扰一下，你会说葡萄牙语吗？",
            "ar" to "عذراً، هل تتحدث البرتغالية؟",
            "ru" to "Извините, вы говорите по-португальски?",
            "nl" to "Pardon, spreekt u Portugees?",
            "tr" to "Affedersiniz, Portekizce biliyor musunuz?",
            "hi" to "माफ़ कीजिए, क्या आप पुर्तगाली बोलते हैं?",
            "pl" to "Przepraszam, czy mówi pan po portugalsku?",
            "sv" to "Ursäkta, talar du portugisiska?"
        )
    ),

    // HOTEL
    TravelPhraseItem(
        id = "hotel_1",
        category = TravelCategory.HOTEL,
        portuguese = "Oi, bom dia, onde fica o hotel mais perto?",
        translations = mapOf(
            "pt" to "Oi, bom dia, onde fica o hotel mais perto?",
            "en" to "Hi, good morning, where is the nearest hotel?",
            "es" to "Hola, buenos días, ¿dónde está el hotel más cercano?",
            "fr" to "Bonjour, où se trouve l'hôtel le plus proche ?",
            "it" to "Ciao, buongiorno, dov'è l'hotel più vicino?",
            "de" to "Hallo, guten Morgen, wo ist das nächste Hotel?",
            "ja" to "こんにちは、一番近いホテルはどこですか？",
            "ko" to "안녕하세요, 가장 가까운 호텔이 어디에 있나요?",
            "zh" to "你好，早上好，最近的酒店在哪里？",
            "ar" to "مرحباً، صباح الخير، أين يقع أقرب فندق؟",
            "ru" to "Здравствуйте, где находится ближайший отель?",
            "nl" to "Hoi, goedemorgen, waar is het dichtstbijzijnde hotel?",
            "tr" to "Merhaba, günaydın, en yakın otel nerede?",
            "hi" to "नमस्ते, सबसे नज़दीकी होटल कहाँ है?",
            "pl" to "Cześć, gdzie jest najbliższy hotel?",
            "sv" to "Hej, god morgon, var ligger närmaste hotell?"
        )
    ),
    TravelPhraseItem(
        id = "hotel_2",
        category = TravelCategory.HOTEL,
        portuguese = "Tenho uma reserva no meu nome.",
        translations = mapOf(
            "pt" to "Tenho uma reserva no meu nome.",
            "en" to "I have a reservation under my name.",
            "es" to "Tengo una reserva a mi nombre.",
            "fr" to "J'ai une réservation à mon nom.",
            "it" to "Ho una prenotazione a mio nome.",
            "de" to "Ich habe eine Reservierung auf meinen Namen.",
            "ja" to "私の名前で予約しています。",
            "ko" to "제 이름으로 예약이 되어 있습니다.",
            "zh" to "我用我的名字预订了房间。",
            "ar" to "لدي حجز باسمي.",
            "ru" to "У меня бронь на моё имя.",
            "nl" to "Ik heb een reservering op mijn naam.",
            "tr" to "Adıma bir rezervasyonum var.",
            "hi" to "मेरे नाम से एक बुकिंग है।",
            "pl" to "Mam rezerwację na swoje nazwisko.",
            "sv" to "Jag har en bokning i mitt namn."
        )
    ),
    TravelPhraseItem(
        id = "hotel_3",
        category = TravelCategory.HOTEL,
        portuguese = "Qual é a senha do Wi-Fi e o horário do café da manhã?",
        translations = mapOf(
            "pt" to "Qual é a senha do Wi-Fi e o horário do café da manhã?",
            "en" to "What is the Wi-Fi password and what time is breakfast?",
            "es" to "¿Cuál es la contraseña del Wi-Fi y el horario del desayuno?",
            "fr" to "Quel est le mot de passe Wi-Fi et l'heure du petit-déjeuner ?",
            "it" to "Qual è la password del Wi-Fi e l'orario della colazione?",
            "de" to "Wie lautet das WLAN-Passwort und wann gibt es Frühstück?",
            "ja" to "Wi-Fiのパスワードと朝食の時間は何時ですか？",
            "ko" to "와이파이 비밀번호와 조식 시간은 언제인가요?",
            "zh" to "Wi-Fi密码是多少？早餐几点开始？",
            "ar" to "ما هي كلمة مرور الواي فاي وما موعد الإفطار؟",
            "ru" to "Какой пароль от Wi-Fi и во сколько завтрак?",
            "nl" to "Wat is het wifi-wachtwoord en hoe laat is het ontbijt?",
            "tr" to "Wi-Fi şifresi nedir ve kahvaltı saat kaçta?",
            "hi" to "वाई-फ़ाई का पासवर्ड क्या है और नाश्ता कितने बजे है?",
            "pl" to "Jaki jest klucz Wi-Fi i o której jest śniadanie?",
            "sv" to "Vad är lösenordet till Wi-Fi och när serveras frukost?"
        )
    ),

    // COMIDA
    TravelPhraseItem(
        id = "food_1",
        category = TravelCategory.FOOD,
        portuguese = "Pode trazer o cardápio, por favor?",
        translations = mapOf(
            "pt" to "Pode trazer o cardápio, por favor?",
            "en" to "Could you bring the menu, please?",
            "es" to "¿Puede traer el menú, por favor?",
            "fr" to "Pouvez-vous apporter la carte, s'il vous plaît ?",
            "it" to "Può portare il menu, per favore?",
            "de" to "Könnten Sie bitte die Speisekarte bringen?",
            "ja" to "メニューを持ってきていただけますか？",
            "ko" to "메뉴판 좀 가져다 주시겠어요?",
            "zh" to "请把菜单拿给我好吗？",
            "ar" to "هل يمكنك إحضار القائمة من فضلك؟",
            "ru" to "Принесите меню, пожалуйста.",
            "nl" to "Kunt u de menukaart brengen, alstublieft?",
            "tr" to "Menüyü getirebilir misiniz, lütfen?",
            "hi" to "कृपया मेनू ला सकते हैं?",
            "pl" to "Czy mogę prosić o menu?",
            "sv" to "Kan du ta hit menyn, tack?"
        )
    ),
    TravelPhraseItem(
        id = "food_2",
        category = TravelCategory.FOOD,
        portuguese = "A conta, por favor. Aceita cartão?",
        translations = mapOf(
            "pt" to "A conta, por favor. Aceita cartão?",
            "en" to "The check, please. Do you accept cards?",
            "es" to "La cuenta, por favor. ¿Aceptan tarjeta?",
            "fr" to "L'addition, s'il vous plaît. Acceptez-vous la carte ?",
            "it" to "Il conto, per favore. Accettate la carta?",
            "de" to "Die Rechnung, bitte. Akzeptieren Sie Karte?",
            "ja" to "お会計をお願いします。カードは使えますか？",
            "ko" to "계산서 주세요. 카드 결제 되나요?",
            "zh" to "请结账。可以刷卡吗？",
            "ar" to "الحساب من فضلك. هل تقبلون البطاقة؟",
            "ru" to "Счёт, пожалуйста. Вы принимаете карту?",
            "nl" to "De rekening, alstublieft. Accepteert u een pas?",
            "tr" to "Hesap lütfen. Kart kabul ediyor musunuz?",
            "hi" to "बिल दीजिए कृपया। क्या कार्ड चलता है?",
            "pl" to "Poproszę rachunek. Czy mogę zapłacić kartą?",
            "sv" to "Notan, tack. Tar ni kort?"
        )
    ),
    TravelPhraseItem(
        id = "food_3",
        category = TravelCategory.FOOD,
        portuguese = "Uma água sem gás, por favor.",
        translations = mapOf(
            "pt" to "Uma água sem gás, por favor.",
            "en" to "One still water, please.",
            "es" to "Un agua sin gas, por favor.",
            "fr" to "Une eau plate, s'il vous plaît.",
            "it" to "Un'acqua naturale, per favore.",
            "de" to "Ein stilles Wasser, bitte.",
            "ja" to "炭酸なしの水を一つお願いします。",
            "ko" to "생수 한 병 주세요.",
            "zh" to "请给我一瓶矿泉水。",
            "ar" to "زجاجة ماء عادي من فضلك.",
            "ru" to "Одну воду без газа, пожалуйста.",
            "nl" to "Een plat water, alstublieft.",
            "tr" to "Bir şişe su, lütfen.",
            "hi" to "कृपया एक सादा पानी दें।",
            "pl" to "Poproszę wodę niegazowaną.",
            "sv" to "Ett stilla vatten, tack."
        )
    ),

    // TRANSPORTE
    TravelPhraseItem(
        id = "trans_1",
        category = TravelCategory.TRANSPORT,
        portuguese = "Por favor, me leve para o aeroporto.",
        translations = mapOf(
            "pt" to "Por favor, me leve para o aeroporto.",
            "en" to "Please take me to the airport.",
            "es" to "Por favor, lléveme al aeropuerto.",
            "fr" to "S'il vous plaît, emmenez-moi à l'aéroport.",
            "it" to "Per favore, mi porti in aeroporto.",
            "de" to "Bitte bringen Sie mich zum Flughafen.",
            "ja" to "空港までお願いします。",
            "ko" to "공항으로 데려다 주세요.",
            "zh" to "请送我去机场。",
            "ar" to "من فضلك خذني إلى المطار.",
            "ru" to "Пожалуйста, отвезите меня в аэропорт.",
            "nl" to "Brengt u mij alstublieft naar de luchthaven.",
            "tr" to "Lütfen beni havaalanına götürün.",
            "hi" to "कृपया मुझे हवाई अड्डे ले चलें।",
            "pl" to "Proszę zawieźć mnie na lotnisko.",
            "sv" to "Snälla, kör mig till flygplatsen."
        )
    ),
    TravelPhraseItem(
        id = "trans_2",
        category = TravelCategory.TRANSPORT,
        portuguese = "Onde fica a estação de metrô mais próxima?",
        translations = mapOf(
            "pt" to "Onde fica a estação de metrô mais próxima?",
            "en" to "Where is the nearest subway station?",
            "es" to "¿Dónde está la estación de metro más cercana?",
            "fr" to "Où est la station de métro la plus proche ?",
            "it" to "Dov'è la stazione della metro più vicina?",
            "de" to "Wo ist die nächste U-Bahn-Station?",
            "ja" to "一番近い地下鉄の駅はどこですか？",
            "ko" to "가장 가까운 지하철역이 어디인가요?",
            "zh" to "最近的地铁站在哪里？",
            "ar" to "أين تقع أقرب محطة مترو؟",
            "ru" to "Где ближайшая станция метро?",
            "nl" to "Waar is het dichtstbijzijnde metrostation?",
            "tr" to "En yakın metro istasyonu nerede?",
            "hi" to "सबसे नज़दीकी मेट्रो स्टेशन कहाँ है?",
            "pl" to "Gdzie jest najbliższa stacja metra?",
            "sv" to "Var ligger närmaste tunnelbanestation?"
        )
    )
)
