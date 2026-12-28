// Серверные данные схематичных поэтажных планов корпусов ПетрГУ.
// Используется ТОЛЬКО в серверном API (/api/map/gk) после проверки сессии ИАИС.

export const GK_MAP_META = {
  "building": "Главный корпус",
  "address": "пр. Ленина, 33",
  "worldW": 1200,
  "worldH": 760,
  "metersPerUnit": 0.12,
  "availableFloors": [
    5,
    4,
    3,
    2,
    1
  ],
  "defaultBuilding": "gk"
};

export const GK_CATEGORIES = [
  {
    "id": "room",
    "label": "Аудитории",
    "color": "#5B8DEF"
  },
  {
    "id": "lab",
    "label": "Комп. и лаб.",
    "color": "#38BDF8"
  },
  {
    "id": "hall",
    "label": "Залы и спорт",
    "color": "#F59E0B"
  },
  {
    "id": "food",
    "label": "Еда",
    "color": "#FB923C"
  },
  {
    "id": "admin",
    "label": "Дирекции и каф.",
    "color": "#34D399"
  },
  {
    "id": "wc",
    "label": "Туалеты",
    "color": "#F472B6"
  },
  {
    "id": "stairs",
    "label": "Лестницы",
    "color": "#94A3B8"
  },
  {
    "id": "exit",
    "label": "Вход",
    "color": "#10B981"
  }
];

export const GK_BUILDINGS = {
  "gk": {
    "id": "gk",
    "code": "ГК",
    "name": "Главный корпус",
    "address": "пр. Ленина, 33",
    "worldW": 1200,
    "worldH": 760,
    "metersPerUnit": 0.12,
    "availableFloors": [
      5,
      4,
      3,
      2,
      1
    ],
    "defaultFloor": 1,
    "defaultStartId": "gk-1-main-entrance",
    "defaultEndId": "gk-2-canteen",
    "floors": {
      "1": {
        "id": 1,
        "shortLabel": "1",
        "label": "1 этаж",
        "subtitle": "Главный вход, библиотека, читальный зал, касса, стипендии, приёмная комиссия, 146–153 (через 2 эт.)",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 60,
            "y": 250,
            "w": 150,
            "h": 220
          },
          {
            "x": 60,
            "y": 470,
            "w": 154,
            "h": 240
          },
          {
            "x": 208,
            "y": 468,
            "w": 460,
            "h": 130
          },
          {
            "x": 562,
            "y": 140,
            "w": 120,
            "h": 330
          },
          {
            "x": 960,
            "y": 232,
            "w": 168,
            "h": 288
          }
        ],
        "corridors": [
          {
            "x": 120,
            "y": 256,
            "w": 26,
            "h": 284
          },
          {
            "x": 120,
            "y": 518,
            "w": 540,
            "h": 26
          },
          {
            "x": 612,
            "y": 152,
            "w": 22,
            "h": 370
          },
          {
            "x": 1018,
            "y": 296,
            "w": 26,
            "h": 216
          }
        ],
        "wingLabels": [
          {
            "x": 135,
            "y": 236,
            "text": "Левое крыло (Библиотека)"
          },
          {
            "x": 622,
            "y": 128,
            "text": "Между этажами · Иннопарк"
          },
          {
            "x": 1044,
            "y": 218,
            "text": "Правое крыло · вход со 2 эт. по Л4"
          },
          {
            "x": 450,
            "y": 626,
            "text": "Главный вход · пр. Ленина, 33"
          }
        ],
        "places": [
          {
            "id": "gk-1-101",
            "floor": 1,
            "code": "101",
            "name": "Сектор редкой книги",
            "category": "hall",
            "x": 66,
            "y": 256,
            "w": 52,
            "h": 62,
            "doorNode": "n1-l-top",
            "description": "Сектор редкой книги Научной библиотеки ПетрГУ.",
            "aliases": [
              "библиотека",
              "редкая книга"
            ],
            "popular": false
          },
          {
            "id": "gk-1-103",
            "floor": 1,
            "code": "103",
            "name": "Отдел библ. процессов",
            "category": "admin",
            "x": 66,
            "y": 320,
            "w": 52,
            "h": 34,
            "doorNode": "n1-l-mid",
            "description": "Отдел информации библиотечных процессов.",
            "aliases": [
              "библиотека"
            ],
            "popular": false
          },
          {
            "id": "gk-1-abonement",
            "floor": 1,
            "code": "№ 1",
            "name": "Абонемент библиотеки",
            "category": "hall",
            "x": 66,
            "y": 356,
            "w": 52,
            "h": 110,
            "doorNode": "n1-l-stairs",
            "description": "Абонемент научной и художественной литературы.",
            "aliases": [
              "абонемент",
              "книги",
              "библиотека"
            ],
            "popular": true
          },
          {
            "id": "gk-1-l-stairs-top",
            "floor": 1,
            "code": "Л",
            "name": "Запасная лестница",
            "category": "stairs",
            "x": 148,
            "y": 256,
            "w": 56,
            "h": 26,
            "doorNode": "n1-l-top",
            "description": "Северная лестница левого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-1-102a",
            "floor": 1,
            "code": "102а",
            "name": "Кабинет 102а",
            "category": "admin",
            "x": 148,
            "y": 284,
            "w": 56,
            "h": 24,
            "doorNode": "n1-l-top",
            "description": "Кабинет Научной библиотеки.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-1-102",
            "floor": 1,
            "code": "102",
            "name": "Отдел каталогов",
            "category": "admin",
            "x": 148,
            "y": 310,
            "w": 56,
            "h": 52,
            "doorNode": "n1-l-mid",
            "description": "Отдел компьютерной обработки документов и каталогов.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-1-104",
            "floor": 1,
            "code": "104",
            "name": "Отдел комплектования",
            "category": "admin",
            "x": 148,
            "y": 364,
            "w": 56,
            "h": 38,
            "doorNode": "n1-l-mid",
            "description": "Отдел комплектования библиотеки.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-1-l-stairs",
            "floor": 1,
            "code": "Л1",
            "name": "Левая лестница",
            "category": "stairs",
            "x": 148,
            "y": 404,
            "w": 56,
            "h": 62,
            "doorNode": "n1-l-stairs",
            "description": "Основная лестница левого крыла (подъём к Актовому залу и ауд. 201–407).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-1-3",
            "floor": 1,
            "code": "№ 3",
            "name": "Справочный отдел",
            "category": "hall",
            "x": 66,
            "y": 502,
            "w": 56,
            "h": 54,
            "doorNode": "n1-l-junc",
            "description": "Справочно-библиографический отдел Научной библиотеки.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-1-lib-hall",
            "floor": 1,
            "code": "БИБ",
            "name": "Библиотека (холл)",
            "category": "hall",
            "x": 124,
            "y": 502,
            "w": 82,
            "h": 54,
            "doorNode": "n1-l-junc",
            "description": "Вход в Научную библиотеку ПетрГУ.",
            "aliases": [
              "библиотека",
              "книги"
            ],
            "popular": true
          },
          {
            "id": "gk-1-reading-hall",
            "floor": 1,
            "code": "ЧЗ",
            "name": "Читальный зал",
            "category": "hall",
            "x": 74,
            "y": 566,
            "w": 134,
            "h": 134,
            "doorNode": "n1-l-hall",
            "description": "Большой читальный зал Научной библиотеки ПетрГУ — тихая зона для учёбы.",
            "aliases": [
              "читальный зал",
              "читалка",
              "библиотека"
            ],
            "popular": true
          },
          {
            "id": "gk-1-main-entrance",
            "floor": 1,
            "code": "ВХОД",
            "name": "Главный вход (пр. Ленина, 33)",
            "category": "exit",
            "x": 582,
            "y": 554,
            "w": 82,
            "h": 44,
            "doorNode": "n1-c-lobby",
            "description": "Центральный вход в Главный корпус ПетрГУ со стороны пр. Ленина.",
            "aliases": [
              "вход",
              "главный вход",
              "вестибюль",
              "вахта"
            ],
            "popular": true
          },
          {
            "id": "gk-1-central-stairs",
            "floor": 1,
            "code": "Л2",
            "name": "Главная лестница",
            "category": "stairs",
            "x": 568,
            "y": 424,
            "w": 108,
            "h": 42,
            "doorNode": "n1-n-stairs-s",
            "description": "Главная парадная лестница (подъём на полуэтаж Иннопарка и на 2–4 этажи).",
            "aliases": [
              "центральная",
              "лестница"
            ],
            "popular": true
          },
          {
            "id": "gk-1-154",
            "floor": 1,
            "code": "154",
            "name": "Молодёжный иннопарк",
            "category": "lab",
            "x": 568,
            "y": 384,
            "w": 42,
            "h": 34,
            "doorNode": "n1-n-1",
            "description": "Молодёжный иннопарк ПетрГУ (между 1 и 2 этажами).",
            "aliases": [
              "иннопарк"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-1-155",
            "floor": 1,
            "code": "155",
            "name": "Молодёжный иннопарк",
            "category": "lab",
            "x": 636,
            "y": 384,
            "w": 40,
            "h": 34,
            "doorNode": "n1-n-1",
            "description": "Молодёжный иннопарк ПетрГУ (между 1 и 2 этажами).",
            "aliases": [
              "иннопарк"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-1-156",
            "floor": 1,
            "code": "156",
            "name": "Молодёжный иннопарк",
            "category": "lab",
            "x": 568,
            "y": 334,
            "w": 42,
            "h": 48,
            "doorNode": "n1-n-1",
            "description": "Молодёжный иннопарк ПетрГУ (между 1 и 2 этажами).",
            "aliases": [
              "иннопарк"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-1-157",
            "floor": 1,
            "code": "157",
            "name": "Молодёжный иннопарк",
            "category": "lab",
            "x": 636,
            "y": 334,
            "w": 40,
            "h": 48,
            "doorNode": "n1-n-1",
            "description": "Молодёжный иннопарк ПетрГУ (между 1 и 2 этажами).",
            "aliases": [
              "иннопарк"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-1-158",
            "floor": 1,
            "code": "158",
            "name": "Молодёжный иннопарк",
            "category": "hall",
            "x": 568,
            "y": 256,
            "w": 108,
            "h": 76,
            "doorNode": "n1-n-2",
            "description": "Основной зал Молодёжного иннопарка (между 1 и 2 этажами).",
            "aliases": [
              "иннопарк",
              "коворкинг",
              "молодежный"
            ],
            "popular": true,
            "mezzanine": true
          },
          {
            "id": "gk-1-lab-x",
            "floor": 1,
            "code": "ЛАБ Х",
            "name": "Лаборатория «Х»",
            "category": "lab",
            "x": 568,
            "y": 146,
            "w": 108,
            "h": 96,
            "doorNode": "n1-n-3",
            "description": "Учебная лаборатория «Х» (между 1 и 2 этажами).",
            "aliases": [
              "лаборатория х"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-1-152",
            "floor": 1,
            "code": "152",
            "name": "Аудитория 152",
            "category": "room",
            "x": 966,
            "y": 238,
            "w": 156,
            "h": 56,
            "doorNode": "n1-r-n2",
            "description": "Большая учебная аудитория 152 (спуск со 2 этажа по Л4).",
            "aliases": [
              "аудитория 152"
            ],
            "popular": true
          },
          {
            "id": "gk-1-153",
            "floor": 1,
            "code": "153",
            "name": "Лаб. робототехники",
            "category": "lab",
            "x": 966,
            "y": 298,
            "w": 50,
            "h": 72,
            "doorNode": "n1-r-n2",
            "description": "Лаборатория робототехники (спуск со 2 этажа по Л4).",
            "aliases": [
              "робототехника",
              "лаборатория"
            ],
            "popular": false
          },
          {
            "id": "gk-1-150",
            "floor": 1,
            "code": "150",
            "name": "Лаб. 3D-моделирования",
            "category": "lab",
            "x": 1046,
            "y": 298,
            "w": 76,
            "h": 36,
            "doorNode": "n1-r-n2",
            "description": "Лаборатория 3D-моделирования и прототипирования.",
            "aliases": [
              "3d",
              "лаборатория"
            ],
            "popular": false
          },
          {
            "id": "gk-1-148",
            "floor": 1,
            "code": "148/146",
            "name": "Аудитория 146 / 148",
            "category": "room",
            "x": 1046,
            "y": 336,
            "w": 76,
            "h": 128,
            "doorNode": "n1-r-n1",
            "description": "Учебная аудитория 146 / 148 (вход со 2 этажа вниз по лестнице Л4).",
            "aliases": [
              "146",
              "148",
              "аудитория"
            ],
            "popular": true
          },
          {
            "id": "gk-1-r-wc",
            "floor": 1,
            "code": "WC М",
            "name": "Мужской туалет",
            "category": "wc",
            "x": 966,
            "y": 374,
            "w": 50,
            "h": 44,
            "doorNode": "n1-r-n1",
            "description": "Мужской санузел в правом крыле 1 этажа.",
            "aliases": [
              "туалет",
              "мужской",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "gk-1-r-stairs",
            "floor": 1,
            "code": "Л4",
            "name": "Правая лестница",
            "category": "stairs",
            "x": 966,
            "y": 456,
            "w": 48,
            "h": 58,
            "doorNode": "n1-r-stairs",
            "description": "Лестница правого крыла — единственный проход к 146–153 (через 2 этаж).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-1-106",
            "floor": 1,
            "code": "106",
            "name": "Директор библ.",
            "category": "admin",
            "x": 212,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n1-c1",
            "description": "Кабинет директора Научной библиотеки.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-1-108",
            "floor": 1,
            "code": "108",
            "name": "Каб. 108",
            "category": "admin",
            "x": 248,
            "y": 472,
            "w": 30,
            "h": 44,
            "doorNode": "n1-c1",
            "description": "Кабинет Научной библиотеки.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-1-110",
            "floor": 1,
            "code": "110",
            "name": "Расчёт з/п",
            "category": "admin",
            "x": 280,
            "y": 472,
            "w": 36,
            "h": 44,
            "doorNode": "n1-c1",
            "description": "Группа расчётов заработной платы.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-1-112",
            "floor": 1,
            "code": "112",
            "name": "Касса",
            "category": "admin",
            "x": 318,
            "y": 472,
            "w": 30,
            "h": 44,
            "doorNode": "n1-c2",
            "description": "Касса университета.",
            "aliases": [
              "касса",
              "оплата"
            ],
            "popular": true
          },
          {
            "id": "gk-cn-1-114",
            "floor": 1,
            "code": "114",
            "name": "Гл. бух.",
            "category": "admin",
            "x": 350,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n1-c2",
            "description": "Главный бухгалтер.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-1-116",
            "floor": 1,
            "code": "116",
            "name": "Стипендии и общ.",
            "category": "admin",
            "x": 380,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n1-c3",
            "description": "Группа расчётов стипендий и платы за общежитие студентов.",
            "aliases": [
              "стипендия",
              "общежитие",
              "оплата",
              "бухгалтерия"
            ],
            "popular": true
          },
          {
            "id": "gk-cn-1-118",
            "floor": 1,
            "code": "118",
            "name": "Бух. сопр.",
            "category": "admin",
            "x": 416,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n1-c3",
            "description": "Отдел бухгалтерского сопровождения проектов.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-1-120",
            "floor": 1,
            "code": "120",
            "name": "Упр. экономики",
            "category": "admin",
            "x": 446,
            "y": 472,
            "w": 40,
            "h": 44,
            "doorNode": "n1-c4",
            "description": "Управление экономики (приёмная и начальник).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-1-122",
            "floor": 1,
            "code": "122",
            "name": "Маркетинг",
            "category": "admin",
            "x": 488,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n1-c4",
            "description": "Отдел маркетинга (122, 122а).",
            "aliases": [
              "122а",
              "маркетинг"
            ],
            "popular": false
          },
          {
            "id": "gk-cn-1-wc-ж",
            "floor": 1,
            "code": "WC Ж",
            "name": "Женский туалет",
            "category": "wc",
            "x": 518,
            "y": 472,
            "w": 22,
            "h": 44,
            "doorNode": "n1-c-stairs-w",
            "description": "Женский санузел в центральной части 1 этажа.",
            "aliases": [
              "туалет",
              "женский",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "gk-cn-1-л2-з",
            "floor": 1,
            "code": "Л2-з",
            "name": "Лестница",
            "category": "stairs",
            "x": 542,
            "y": 472,
            "w": 30,
            "h": 44,
            "doorNode": "n1-c-stairs-w",
            "description": "Центрально-западная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-1-109",
            "floor": 1,
            "code": "109",
            "name": "Отдел кадров",
            "category": "admin",
            "x": 212,
            "y": 546,
            "w": 42,
            "h": 46,
            "doorNode": "n1-c1",
            "description": "Отдел кадров ПетрГУ (каб. 109).",
            "aliases": [
              "кадры"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-1-111",
            "floor": 1,
            "code": "111",
            "name": "Зам. гл. бух.",
            "category": "admin",
            "x": 256,
            "y": 546,
            "w": 28,
            "h": 46,
            "doorNode": "n1-c1",
            "description": "Заместитель главного бухгалтера.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-1-115",
            "floor": 1,
            "code": "115",
            "name": "Отдел кадров",
            "category": "admin",
            "x": 286,
            "y": 546,
            "w": 52,
            "h": 46,
            "doorNode": "n1-c2",
            "description": "Отдел кадров ПетрГУ (каб. 115).",
            "aliases": [
              "кадры",
              "справки"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-1-117",
            "floor": 1,
            "code": "117",
            "name": "Зам. гл. бух.",
            "category": "admin",
            "x": 340,
            "y": 546,
            "w": 32,
            "h": 46,
            "doorNode": "n1-c2",
            "description": "Заместитель главного бухгалтера.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-1-121",
            "floor": 1,
            "code": "121",
            "name": "Отдел расчётов",
            "category": "admin",
            "x": 374,
            "y": 546,
            "w": 44,
            "h": 46,
            "doorNode": "n1-c3",
            "description": "Отдел расчётов (оплата обучения).",
            "aliases": [
              "оплата",
              "договор"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-1-125",
            "floor": 1,
            "code": "125",
            "name": "ПФО",
            "category": "admin",
            "x": 420,
            "y": 546,
            "w": 44,
            "h": 46,
            "doorNode": "n1-c3",
            "description": "Планово-финансовый отдел.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-1-127",
            "floor": 1,
            "code": "127",
            "name": "Приёмная комиссия",
            "category": "admin",
            "x": 466,
            "y": 546,
            "w": 50,
            "h": 46,
            "doorNode": "n1-c4",
            "description": "Приёмная комиссия ПетрГУ.",
            "aliases": [
              "приемная комиссия",
              "поступление"
            ],
            "popular": true
          },
          {
            "id": "gk-cs-1-127а",
            "floor": 1,
            "code": "127а",
            "name": "Секретарь ПК",
            "category": "admin",
            "x": 518,
            "y": 546,
            "w": 44,
            "h": 46,
            "doorNode": "n1-c-stairs-w",
            "description": "Ответственный секретарь приёмной комиссии.",
            "aliases": [
              "приемная комиссия"
            ],
            "popular": false
          }
        ],
        "footprintPaths": [
          "M 60 250 H 210 V 470 H 60 Z",
          "M 60 470 H 214 V 710 H 60 Z",
          "M 208 468 H 668 V 598 H 208 Z",
          "M 562 140 H 682 V 470 H 562 Z",
          "M 960 232 H 1128 V 520 H 960 Z"
        ]
      },
      "2": {
        "id": 2,
        "shortLabel": "2",
        "label": "2 этаж",
        "subtitle": "Актовый зал, ректорат, музей, профком, диспетчерская, столовая, кафе, дирекция ИМИТ",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 60,
            "y": 250,
            "w": 150,
            "h": 220
          },
          {
            "x": 60,
            "y": 470,
            "w": 154,
            "h": 240
          },
          {
            "x": 208,
            "y": 468,
            "w": 756,
            "h": 130
          },
          {
            "x": 562,
            "y": 72,
            "w": 120,
            "h": 398
          },
          {
            "x": 898,
            "y": 206,
            "w": 64,
            "h": 104
          },
          {
            "x": 960,
            "y": 252,
            "w": 168,
            "h": 460
          }
        ],
        "corridors": [
          {
            "x": 120,
            "y": 256,
            "w": 26,
            "h": 284
          },
          {
            "x": 120,
            "y": 518,
            "w": 924,
            "h": 26
          },
          {
            "x": 612,
            "y": 160,
            "w": 22,
            "h": 362
          },
          {
            "x": 952,
            "y": 286,
            "w": 92,
            "h": 16
          },
          {
            "x": 1018,
            "y": 294,
            "w": 26,
            "h": 410
          }
        ],
        "wingLabels": [
          {
            "x": 135,
            "y": 236,
            "text": "Левое крыло (ул. Анохина)"
          },
          {
            "x": 622,
            "y": 54,
            "text": "Северное крыло (Столовая)"
          },
          {
            "x": 1044,
            "y": 238,
            "text": "Правое крыло (ИМИТ)"
          },
          {
            "x": 622,
            "y": 626,
            "text": "Главный фасад · пр. Ленина, 33"
          }
        ],
        "places": [
          {
            "id": "gk-2-201",
            "floor": 2,
            "code": "201",
            "name": "Аудитория 201",
            "category": "room",
            "x": 66,
            "y": 256,
            "w": 52,
            "h": 34,
            "doorNode": "n2-l-top",
            "description": "Аудитория 201 в левом крыле 2 этажа.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-203",
            "floor": 2,
            "code": "203",
            "name": "Аудитория 203",
            "category": "room",
            "x": 66,
            "y": 292,
            "w": 52,
            "h": 56,
            "doorNode": "n2-l-mid",
            "description": "Аудитория 203 в левом крыле 2 этажа.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-205",
            "floor": 2,
            "code": "205",
            "name": "Аудитория 205",
            "category": "room",
            "x": 66,
            "y": 350,
            "w": 52,
            "h": 56,
            "doorNode": "n2-l-mid",
            "description": "Аудитория 205 в левом крыле 2 этажа.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-207",
            "floor": 2,
            "code": "207",
            "name": "Аудитория 207",
            "category": "room",
            "x": 66,
            "y": 408,
            "w": 52,
            "h": 58,
            "doorNode": "n2-l-stairs",
            "description": "Аудитория 207 в левом крыле 2 этажа.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-l-stairs-top",
            "floor": 2,
            "code": "Л",
            "name": "Запасная лестница",
            "category": "stairs",
            "x": 148,
            "y": 256,
            "w": 56,
            "h": 26,
            "doorNode": "n2-l-top",
            "description": "Северная лестница левого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-202",
            "floor": 2,
            "code": "202",
            "name": "Аудитория 202",
            "category": "room",
            "x": 148,
            "y": 284,
            "w": 56,
            "h": 48,
            "doorNode": "n2-l-mid",
            "description": "Аудитория 202 в левом крыле.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-204",
            "floor": 2,
            "code": "204",
            "name": "Кабинет 204",
            "category": "room",
            "x": 148,
            "y": 334,
            "w": 56,
            "h": 22,
            "doorNode": "n2-l-mid",
            "description": "Кабинет 204.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-206",
            "floor": 2,
            "code": "206",
            "name": "Кабинет 206",
            "category": "room",
            "x": 148,
            "y": 358,
            "w": 56,
            "h": 22,
            "doorNode": "n2-l-mid",
            "description": "Кабинет 206.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-208",
            "floor": 2,
            "code": "208",
            "name": "Кабинет 208",
            "category": "room",
            "x": 148,
            "y": 382,
            "w": 56,
            "h": 20,
            "doorNode": "n2-l-stairs",
            "description": "Кабинет 208.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-l-stairs",
            "floor": 2,
            "code": "Л1",
            "name": "Левая лестница",
            "category": "stairs",
            "x": 148,
            "y": 404,
            "w": 56,
            "h": 62,
            "doorNode": "n2-l-stairs",
            "description": "Основная лестница левого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-act-hall",
            "floor": 2,
            "code": "АЗ",
            "name": "Актовый зал",
            "category": "hall",
            "x": 74,
            "y": 556,
            "w": 134,
            "h": 144,
            "doorNode": "n2-l-hall",
            "description": "Большой актовый зал ПетрГУ.",
            "aliases": [
              "актовый",
              "зал",
              "сцена"
            ],
            "popular": true
          },
          {
            "id": "gk-2-n-stairs-s",
            "floor": 2,
            "code": "Л2",
            "name": "Главная лестница",
            "category": "stairs",
            "x": 568,
            "y": 424,
            "w": 108,
            "h": 42,
            "doorNode": "n2-n-stairs-s",
            "description": "Главная парадная лестница к столовой (полуэтаж 2.5) и 3–4 этажам.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-268",
            "floor": 2,
            "code": "268",
            "name": "Каф. теории вероятности",
            "category": "admin",
            "x": 568,
            "y": 388,
            "w": 42,
            "h": 32,
            "doorNode": "n2-n-1",
            "description": "ИМИТ — Кафедра теории вероятности и анализа данных (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-270",
            "floor": 2,
            "code": "270",
            "name": "Каф. прикл. математики",
            "category": "admin",
            "x": 568,
            "y": 354,
            "w": 42,
            "h": 32,
            "doorNode": "n2-n-1",
            "description": "ИМИТ — Кафедра прикладной математики и кибернетики (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-272",
            "floor": 2,
            "code": "272",
            "name": "УНИ",
            "category": "admin",
            "x": 568,
            "y": 326,
            "w": 42,
            "h": 26,
            "doorNode": "n2-n-1",
            "description": "Управление научных исследований (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-274",
            "floor": 2,
            "code": "274",
            "name": "Аудитория 274",
            "category": "room",
            "x": 568,
            "y": 282,
            "w": 42,
            "h": 42,
            "doorNode": "n2-n-2",
            "description": "Учебная аудитория 274 (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-276",
            "floor": 2,
            "code": "276",
            "name": "Отдел науч. проектов",
            "category": "admin",
            "x": 568,
            "y": 250,
            "w": 42,
            "h": 30,
            "doorNode": "n2-n-2",
            "description": "Отдел научных проектов и программ (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-269",
            "floor": 2,
            "code": "269",
            "name": "Зав. корпусом",
            "category": "admin",
            "x": 636,
            "y": 388,
            "w": 40,
            "h": 32,
            "doorNode": "n2-n-1",
            "description": "Заведующие Главным корпусом (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-271",
            "floor": 2,
            "code": "271",
            "name": "Аудитория 271",
            "category": "room",
            "x": 636,
            "y": 338,
            "w": 40,
            "h": 48,
            "doorNode": "n2-n-1",
            "description": "Учебная аудитория 271 (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-273",
            "floor": 2,
            "code": "273",
            "name": "Проректор по НИР",
            "category": "admin",
            "x": 636,
            "y": 314,
            "w": 40,
            "h": 22,
            "doorNode": "n2-n-2",
            "description": "Проректор по НИР (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-275",
            "floor": 2,
            "code": "275",
            "name": "Приёмная НИР",
            "category": "admin",
            "x": 636,
            "y": 290,
            "w": 40,
            "h": 22,
            "doorNode": "n2-n-2",
            "description": "Приёмная проректора по НИР (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-277",
            "floor": 2,
            "code": "277",
            "name": "Зоотехн. лаб.",
            "category": "lab",
            "x": 636,
            "y": 266,
            "w": 40,
            "h": 22,
            "doorNode": "n2-n-2",
            "description": "ИБЭАТ — Учебно-научная зоотехническая лаборатория (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-279",
            "floor": 2,
            "code": "279",
            "name": "Лаб. кормления",
            "category": "lab",
            "x": 636,
            "y": 236,
            "w": 40,
            "h": 28,
            "doorNode": "n2-n-stairs-m",
            "description": "Лаборатория кормления животных (полуэтаж 2.5).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-n-stairs-m",
            "floor": 2,
            "code": "Л3",
            "name": "Лестница у столовой",
            "category": "stairs",
            "x": 568,
            "y": 214,
            "w": 44,
            "h": 32,
            "doorNode": "n2-n-stairs-m",
            "description": "Лестница у столовой — подъём в крыло над спортзалом (3–5 этажи).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-small-hall",
            "floor": 2,
            "code": "МЗ",
            "name": "Малый зал столовой",
            "category": "food",
            "x": 568,
            "y": 162,
            "w": 42,
            "h": 46,
            "doorNode": "n2-n-3",
            "description": "Малый зал студенческой столовой (полуэтаж между 2 и 3 этажами).",
            "aliases": [
              "столовая",
              "еда"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-2-cafe",
            "floor": 2,
            "code": "КАФЕ",
            "name": "Кафе ПетрГУ",
            "category": "food",
            "x": 636,
            "y": 162,
            "w": 40,
            "h": 48,
            "doorNode": "n2-n-3",
            "description": "Студенческое кафе (полуэтаж между 2 и 3 этажами).",
            "aliases": [
              "кафе",
              "кофе",
              "буфет",
              "еда"
            ],
            "popular": true,
            "mezzanine": true
          },
          {
            "id": "gk-2-canteen",
            "floor": 2,
            "code": "СТОЛОВАЯ",
            "name": "Столовая ПетрГУ",
            "category": "food",
            "x": 568,
            "y": 76,
            "w": 108,
            "h": 84,
            "doorNode": "n2-n-3",
            "description": "Главная студенческая столовая (полуэтаж между 2 и 3 этажами).",
            "aliases": [
              "столовая",
              "еда",
              "обед",
              "буфет"
            ],
            "popular": true,
            "mezzanine": true
          },
          {
            "id": "gk-2-265b",
            "floor": 2,
            "code": "265б",
            "name": "Аудитория 265б",
            "category": "room",
            "x": 904,
            "y": 212,
            "w": 46,
            "h": 44,
            "doorNode": "n2-r-pass",
            "description": "Аудитория 265б в переходе правого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-265a",
            "floor": 2,
            "code": "265а",
            "name": "Аудитория 265а",
            "category": "room",
            "x": 904,
            "y": 258,
            "w": 46,
            "h": 46,
            "doorNode": "n2-r-pass",
            "description": "Аудитория 265а в переходе правого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-264a",
            "floor": 2,
            "code": "264а",
            "name": "Отд. эл. ресурсов",
            "category": "admin",
            "x": 966,
            "y": 258,
            "w": 44,
            "h": 34,
            "doorNode": "n2-r-n2",
            "description": "УМУ — Отдел электронных образовательных ресурсов.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-264",
            "floor": 2,
            "code": "264",
            "name": "Проректор ИКБ",
            "category": "admin",
            "x": 1012,
            "y": 258,
            "w": 34,
            "h": 34,
            "doorNode": "n2-r-n2",
            "description": "Приёмная и кабинет проректора ИКБ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-262",
            "floor": 2,
            "code": "262",
            "name": "Эл. обр. ресурсы",
            "category": "admin",
            "x": 1048,
            "y": 258,
            "w": 74,
            "h": 34,
            "doorNode": "n2-r-n2",
            "description": "УМУ — Отдел электронных образовательных ресурсов.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-265",
            "floor": 2,
            "code": "265",
            "name": "Аудитория 265",
            "category": "room",
            "x": 966,
            "y": 304,
            "w": 50,
            "h": 72,
            "doorNode": "n2-r-n2",
            "description": "Учебная аудитория 265.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-r-wc",
            "floor": 2,
            "code": "WC",
            "name": "Туалет (2 этаж)",
            "category": "wc",
            "x": 966,
            "y": 380,
            "w": 50,
            "h": 42,
            "doorNode": "n2-r-n1",
            "description": "Туалет в правом крыле 2 этажа.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "gk-2-r-stairs",
            "floor": 2,
            "code": "Л4",
            "name": "Правая лестница",
            "category": "stairs",
            "x": 966,
            "y": 456,
            "w": 48,
            "h": 58,
            "doorNode": "n2-r-stairs",
            "description": "Лестница правого крыла (вниз к ауд. 146–153, вверх на 3–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-260",
            "floor": 2,
            "code": "260",
            "name": "Аудитория 260",
            "category": "room",
            "x": 1048,
            "y": 296,
            "w": 74,
            "h": 60,
            "doorNode": "n2-r-n2",
            "description": "Учебная аудитория 260.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-258",
            "floor": 2,
            "code": "258",
            "name": "Аудитория 258",
            "category": "room",
            "x": 1048,
            "y": 358,
            "w": 74,
            "h": 62,
            "doorNode": "n2-r-n1",
            "description": "Учебная аудитория 258.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-256",
            "floor": 2,
            "code": "256",
            "name": "Учебный отдел",
            "category": "admin",
            "x": 1048,
            "y": 422,
            "w": 74,
            "h": 28,
            "doorNode": "n2-r-n1",
            "description": "УМУ — Учебный отдел.",
            "aliases": [
              "учебный отдел",
              "уму"
            ],
            "popular": false
          },
          {
            "id": "gk-2-254a",
            "floor": 2,
            "code": "254а",
            "name": "Открытый ун-т",
            "category": "admin",
            "x": 1048,
            "y": 452,
            "w": 74,
            "h": 28,
            "doorNode": "n2-r-n1",
            "description": "Открытый университет / Институт непрерывного образования.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-254",
            "floor": 2,
            "code": "254",
            "name": "Аудитория 254",
            "category": "room",
            "x": 1048,
            "y": 482,
            "w": 74,
            "h": 62,
            "doorNode": "n2-r-junc",
            "description": "Учебная аудитория 254.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-252",
            "floor": 2,
            "code": "252",
            "name": "Каф. ин. языков",
            "category": "admin",
            "x": 1048,
            "y": 546,
            "w": 74,
            "h": 68,
            "doorNode": "n2-r-s1",
            "description": "ИИЯ — Кафедра иностранных языков.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-250",
            "floor": 2,
            "code": "250",
            "name": "Аудитория 250",
            "category": "room",
            "x": 1048,
            "y": 616,
            "w": 74,
            "h": 90,
            "doorNode": "n2-r-s2",
            "description": "Большая учебная аудитория 250.",
            "aliases": [
              "аудитория 250"
            ],
            "popular": true
          },
          {
            "id": "gk-2-261",
            "floor": 2,
            "code": "261",
            "name": "Аудитория 261",
            "category": "room",
            "x": 966,
            "y": 550,
            "w": 50,
            "h": 52,
            "doorNode": "n2-r-s1",
            "description": "Учебная аудитория 261.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-259",
            "floor": 2,
            "code": "259",
            "name": "Отд. профориент.",
            "category": "admin",
            "x": 966,
            "y": 604,
            "w": 50,
            "h": 22,
            "doorNode": "n2-r-s1",
            "description": "Отдел профориентационной работы.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-2-255",
            "floor": 2,
            "code": "255",
            "name": "Дирекция ИМИТ",
            "category": "admin",
            "x": 966,
            "y": 628,
            "w": 50,
            "h": 22,
            "doorNode": "n2-r-s2",
            "description": "Дирекция Института математики и информационных технологий (ИМИТ).",
            "aliases": [
              "имит",
              "деканат",
              "дирекция"
            ],
            "popular": true
          },
          {
            "id": "gk-2-253",
            "floor": 2,
            "code": "253",
            "name": "Дирекция ИМИТ",
            "category": "admin",
            "x": 966,
            "y": 652,
            "w": 50,
            "h": 22,
            "doorNode": "n2-r-s2",
            "description": "Дирекция ИМИТ (каб. 253).",
            "aliases": [
              "имит",
              "деканат",
              "дирекция"
            ],
            "popular": true
          },
          {
            "id": "gk-2-r-stairs-s",
            "floor": 2,
            "code": "Л4-ю",
            "name": "Южная лестница",
            "category": "stairs",
            "x": 966,
            "y": 676,
            "w": 50,
            "h": 30,
            "doorNode": "n2-r-s2",
            "description": "Южная лестница правого крыла (2–3 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-216",
            "floor": 2,
            "code": "216",
            "name": "ФПК",
            "category": "admin",
            "x": 212,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n2-c1",
            "description": "Факультет повышения квалификации.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-р",
            "floor": 2,
            "code": "Р",
            "name": "Каб. ректора",
            "category": "admin",
            "x": 248,
            "y": 472,
            "w": 44,
            "h": 44,
            "doorNode": "n2-c1",
            "description": "Кабинет ректора ПетрГУ.",
            "aliases": [
              "ректор",
              "ректорат"
            ],
            "popular": false
          },
          {
            "id": "gk-cn-2-218",
            "floor": 2,
            "code": "218",
            "name": "Приёмная",
            "category": "admin",
            "x": 294,
            "y": 472,
            "w": 24,
            "h": 44,
            "doorNode": "n2-c2",
            "description": "Приёмная ректора.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-пп",
            "floor": 2,
            "code": "ПП",
            "name": "1-й проректор",
            "category": "admin",
            "x": 320,
            "y": 472,
            "w": 32,
            "h": 44,
            "doorNode": "n2-c2",
            "description": "Кабинет первого проректора.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-220а",
            "floor": 2,
            "code": "220а",
            "name": "Музей ПетрГУ",
            "category": "hall",
            "x": 354,
            "y": 472,
            "w": 54,
            "h": 44,
            "doorNode": "n2-c3",
            "description": "Музей истории ПетрГУ.",
            "aliases": [
              "музей",
              "история"
            ],
            "popular": true
          },
          {
            "id": "gk-cn-2-220",
            "floor": 2,
            "code": "220",
            "name": "Инф.-аналит.",
            "category": "admin",
            "x": 410,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n2-c3",
            "description": "Информационно-аналитический отдел.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-222",
            "floor": 2,
            "code": "222",
            "name": "Каб. 222",
            "category": "admin",
            "x": 440,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n2-c3",
            "description": "Кабинет 222.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-224",
            "floor": 2,
            "code": "224",
            "name": "Каб. 224",
            "category": "admin",
            "x": 468,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n2-c4",
            "description": "Кабинет 224.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-226",
            "floor": 2,
            "code": "226",
            "name": "Орготдел",
            "category": "admin",
            "x": 496,
            "y": 472,
            "w": 32,
            "h": 44,
            "doorNode": "n2-c4",
            "description": "Организационный отдел.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-л2-з",
            "floor": 2,
            "code": "Л2-з",
            "name": "Лестница",
            "category": "stairs",
            "x": 536,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n2-c-stairs-w",
            "description": "Центрально-западная лестница.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-228",
            "floor": 2,
            "code": "228",
            "name": "Прор. восп.",
            "category": "admin",
            "x": 572,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n2-c-stairs-w",
            "description": "Проректор по воспитательной работе.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-230",
            "floor": 2,
            "code": "230",
            "name": "Редакция",
            "category": "admin",
            "x": 656,
            "y": 472,
            "w": 30,
            "h": 44,
            "doorNode": "n2-c5",
            "description": "Редакция журнала «Проблемы анализа».",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-232",
            "floor": 2,
            "code": "232",
            "name": "Межд. деят.",
            "category": "admin",
            "x": 688,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n2-c5",
            "description": "Проректор по международной деятельности.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-234",
            "floor": 2,
            "code": "234",
            "name": "Приёмная",
            "category": "admin",
            "x": 718,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n2-c5",
            "description": "Приёмная проректоров.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-236",
            "floor": 2,
            "code": "236",
            "name": "Прор. уч.",
            "category": "admin",
            "x": 748,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n2-c6",
            "description": "Проректор по учебной работе.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-238",
            "floor": 2,
            "code": "238",
            "name": "УМУ",
            "category": "admin",
            "x": 778,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n2-c6",
            "description": "Учебно-методический отдел УМУ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-240",
            "floor": 2,
            "code": "240",
            "name": "Диспетчерская",
            "category": "admin",
            "x": 808,
            "y": 472,
            "w": 30,
            "h": 44,
            "doorNode": "n2-c6",
            "description": "Учебный отдел / Диспетчерская расписания.",
            "aliases": [
              "диспетчерская",
              "расписание",
              "уму"
            ],
            "popular": true
          },
          {
            "id": "gk-cn-2-242",
            "floor": 2,
            "code": "242",
            "name": "Каф. матан.",
            "category": "admin",
            "x": 840,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n2-c7",
            "description": "ИМИТ — Кафедра математического анализа.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-244",
            "floor": 2,
            "code": "244",
            "name": "Лаб. мол. физ.",
            "category": "lab",
            "x": 870,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n2-c7",
            "description": "ФТИ — Лаборатория молекулярной физики.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-246",
            "floor": 2,
            "code": "246",
            "name": "Лаб. электр.",
            "category": "lab",
            "x": 906,
            "y": 472,
            "w": 32,
            "h": 44,
            "doorNode": "n2-c7",
            "description": "ФТИ — Лаборатория электричества.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-2-248",
            "floor": 2,
            "code": "248",
            "name": "Архив студ.",
            "category": "admin",
            "x": 940,
            "y": 472,
            "w": 24,
            "h": 44,
            "doorNode": "n2-r-stairs",
            "description": "УМУ — Архив студенческих дел.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-215",
            "floor": 2,
            "code": "215",
            "name": "Каф. ИМО",
            "category": "admin",
            "x": 212,
            "y": 546,
            "w": 38,
            "h": 46,
            "doorNode": "n2-c1",
            "description": "ИМИТ — Кафедра информатики и математического обеспечения.",
            "aliases": [
              "имо",
              "имит"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-2-217",
            "floor": 2,
            "code": "217",
            "name": "Лаб. ИКТ",
            "category": "lab",
            "x": 252,
            "y": 546,
            "w": 38,
            "h": 46,
            "doorNode": "n2-c1",
            "description": "ИМИТ — Исследовательская лаборатория ИКТ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-219",
            "floor": 2,
            "code": "219",
            "name": "Пресс-служба",
            "category": "admin",
            "x": 292,
            "y": 546,
            "w": 36,
            "h": 46,
            "doorNode": "n2-c2",
            "description": "Пресс-служба ПетрГУ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-221",
            "floor": 2,
            "code": "221",
            "name": "Конференц-зал",
            "category": "hall",
            "x": 330,
            "y": 546,
            "w": 62,
            "h": 46,
            "doorNode": "n2-c2",
            "description": "Конференц-зал в центральной части 2 этажа.",
            "aliases": [
              "конференц",
              "зал"
            ],
            "popular": true
          },
          {
            "id": "gk-cs-2-223",
            "floor": 2,
            "code": "223",
            "name": "Комп. класс",
            "category": "lab",
            "x": 394,
            "y": 546,
            "w": 48,
            "h": 46,
            "doorNode": "n2-c3",
            "description": "Компьютерный класс 223.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-2-225",
            "floor": 2,
            "code": "225",
            "name": "Юр. отдел",
            "category": "admin",
            "x": 444,
            "y": 546,
            "w": 30,
            "h": 46,
            "doorNode": "n2-c3",
            "description": "Юридический отдел ПетрГУ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-227",
            "floor": 2,
            "code": "227",
            "name": "Профком",
            "category": "admin",
            "x": 476,
            "y": 546,
            "w": 36,
            "h": 46,
            "doorNode": "n2-c4",
            "description": "Студенческий профком обучающихся ПетрГУ.",
            "aliases": [
              "профком",
              "профсоюз"
            ],
            "popular": true
          },
          {
            "id": "gk-cs-2-229-231",
            "floor": 2,
            "code": "229/231",
            "name": "Канцелярия",
            "category": "admin",
            "x": 514,
            "y": 546,
            "w": 40,
            "h": 46,
            "doorNode": "n2-c-stairs-w",
            "description": "Канцелярия университета (229, 231).",
            "aliases": [
              "229",
              "231",
              "канцелярия"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-2-233",
            "floor": 2,
            "code": "233",
            "name": "Каб. 233",
            "category": "admin",
            "x": 556,
            "y": 546,
            "w": 28,
            "h": 46,
            "doorNode": "n2-c-stairs-w",
            "description": "Кабинет 233.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-235",
            "floor": 2,
            "code": "235",
            "name": "Журналы",
            "category": "admin",
            "x": 586,
            "y": 546,
            "w": 34,
            "h": 46,
            "doorNode": "n2-c-lobby",
            "description": "Редакция научных журналов ПетрГУ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-237",
            "floor": 2,
            "code": "237",
            "name": "Комп. класс",
            "category": "lab",
            "x": 622,
            "y": 546,
            "w": 56,
            "h": 46,
            "doorNode": "n2-c-lobby",
            "description": "Компьютерный класс 237.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-2-239",
            "floor": 2,
            "code": "239",
            "name": "Комп. класс",
            "category": "lab",
            "x": 680,
            "y": 546,
            "w": 58,
            "h": 46,
            "doorNode": "n2-c5",
            "description": "Компьютерный класс 239.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-2-241",
            "floor": 2,
            "code": "241",
            "name": "Комп. класс ДО",
            "category": "lab",
            "x": 740,
            "y": 546,
            "w": 60,
            "h": 46,
            "doorNode": "n2-c6",
            "description": "Компьютерный класс ДО (241).",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-2-243",
            "floor": 2,
            "code": "243",
            "name": "УМУ",
            "category": "admin",
            "x": 802,
            "y": 546,
            "w": 30,
            "h": 46,
            "doorNode": "n2-c6",
            "description": "Учебно-методическое управление.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-245",
            "floor": 2,
            "code": "245",
            "name": "Каф. физики",
            "category": "admin",
            "x": 834,
            "y": 546,
            "w": 30,
            "h": 46,
            "doorNode": "n2-c7",
            "description": "ФТИ — Кафедра общей физики.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-247",
            "floor": 2,
            "code": "247",
            "name": "УМУ",
            "category": "admin",
            "x": 866,
            "y": 546,
            "w": 30,
            "h": 46,
            "doorNode": "n2-c7",
            "description": "Учебно-методическое управление.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-2-249-251",
            "floor": 2,
            "code": "249/251",
            "name": "Архив студ.",
            "category": "admin",
            "x": 898,
            "y": 546,
            "w": 46,
            "h": 46,
            "doorNode": "n2-c7",
            "description": "УМУ — Архив студенческих дел (249, 251).",
            "aliases": [
              "249",
              "251",
              "архив"
            ],
            "popular": false
          }
        ],
        "footprintPaths": [
          "M 60 250 H 210 V 470 H 60 Z",
          "M 60 470 H 214 V 710 H 60 Z",
          "M 208 468 H 964 V 598 H 208 Z",
          "M 562 72 H 682 V 470 H 562 Z",
          "M 898 206 H 962 V 310 H 898 Z",
          "M 960 252 H 1128 V 712 H 960 Z"
        ]
      },
      "3": {
        "id": 3,
        "shortLabel": "3",
        "label": "3 этаж",
        "subtitle": "Спортзал, ауд. 361, дирекции ИИПСН и ИФ, 2-й отдел, компьютерные и лингафонные классы",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 60,
            "y": 250,
            "w": 150,
            "h": 348
          },
          {
            "x": 208,
            "y": 468,
            "w": 756,
            "h": 130
          },
          {
            "x": 562,
            "y": 36,
            "w": 120,
            "h": 434
          },
          {
            "x": 960,
            "y": 232,
            "w": 168,
            "h": 480
          }
        ],
        "corridors": [
          {
            "x": 120,
            "y": 256,
            "w": 26,
            "h": 284
          },
          {
            "x": 120,
            "y": 518,
            "w": 924,
            "h": 26
          },
          {
            "x": 612,
            "y": 48,
            "w": 22,
            "h": 204
          },
          {
            "x": 612,
            "y": 420,
            "w": 22,
            "h": 102
          },
          {
            "x": 1018,
            "y": 308,
            "w": 26,
            "h": 396
          }
        ],
        "wingLabels": [
          {
            "x": 135,
            "y": 236,
            "text": "Левое крыло (ИИПСН)"
          },
          {
            "x": 622,
            "y": 14,
            "text": "Северное крыло · вход у столовой"
          },
          {
            "x": 1044,
            "y": 218,
            "text": "Правое крыло (ауд. 348–361)"
          },
          {
            "x": 622,
            "y": 626,
            "text": "Главный фасад · пр. Ленина, 33"
          }
        ],
        "places": [
          {
            "id": "gk-3-301",
            "floor": 3,
            "code": "301",
            "name": "Аудитория 301",
            "category": "room",
            "x": 66,
            "y": 256,
            "w": 52,
            "h": 44,
            "doorNode": "n3-l-top",
            "description": "Аудитория 301.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-303",
            "floor": 3,
            "code": "303",
            "name": "Дирекция ИИПСН",
            "category": "admin",
            "x": 66,
            "y": 302,
            "w": 52,
            "h": 44,
            "doorNode": "n3-l-mid",
            "description": "Дирекция ИИПСН.",
            "aliases": [
              "иипсн",
              "деканат",
              "дирекция"
            ],
            "popular": true
          },
          {
            "id": "gk-3-305",
            "floor": 3,
            "code": "305",
            "name": "Аудитория 305",
            "category": "room",
            "x": 66,
            "y": 348,
            "w": 52,
            "h": 56,
            "doorNode": "n3-l-mid",
            "description": "Аудитория 305.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-307",
            "floor": 3,
            "code": "307",
            "name": "Аудитория 307",
            "category": "room",
            "x": 66,
            "y": 406,
            "w": 52,
            "h": 60,
            "doorNode": "n3-l-stairs",
            "description": "Аудитория 307.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-l-stairs-top",
            "floor": 3,
            "code": "Л",
            "name": "Запасная лестница",
            "category": "stairs",
            "x": 148,
            "y": 256,
            "w": 56,
            "h": 26,
            "doorNode": "n3-l-top",
            "description": "Северная лестница левого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-302",
            "floor": 3,
            "code": "302",
            "name": "Кабинет 302",
            "category": "room",
            "x": 148,
            "y": 284,
            "w": 56,
            "h": 24,
            "doorNode": "n3-l-top",
            "description": "Кабинет 302.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-304",
            "floor": 3,
            "code": "304",
            "name": "Аудитория 304",
            "category": "room",
            "x": 148,
            "y": 310,
            "w": 56,
            "h": 48,
            "doorNode": "n3-l-mid",
            "description": "Аудитория 304.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-306",
            "floor": 3,
            "code": "306",
            "name": "Директор ИИПСН",
            "category": "admin",
            "x": 148,
            "y": 360,
            "w": 56,
            "h": 22,
            "doorNode": "n3-l-mid",
            "description": "Директор и зам. директора ИИПСН.",
            "aliases": [
              "иипсн"
            ],
            "popular": false
          },
          {
            "id": "gk-3-308",
            "floor": 3,
            "code": "308",
            "name": "Каф. философии",
            "category": "admin",
            "x": 148,
            "y": 384,
            "w": 56,
            "h": 20,
            "doorNode": "n3-l-stairs",
            "description": "ИИПСН — Кафедра философии и культурологии.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-l-stairs",
            "floor": 3,
            "code": "Л1",
            "name": "Левая лестница",
            "category": "stairs",
            "x": 148,
            "y": 406,
            "w": 56,
            "h": 60,
            "doorNode": "n3-l-stairs",
            "description": "Основная лестница левого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-307a",
            "floor": 3,
            "code": "307а",
            "name": "Каф. отеч. истории",
            "category": "admin",
            "x": 66,
            "y": 494,
            "w": 56,
            "h": 56,
            "doorNode": "n3-l-junc",
            "description": "ИИПСН — Кафедра отечественной истории.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-309a",
            "floor": 3,
            "code": "309а",
            "name": "Театр «ТИС»",
            "category": "hall",
            "x": 124,
            "y": 548,
            "w": 82,
            "h": 44,
            "doorNode": "n3-l-junc",
            "description": "Студенческий театр «ТИС».",
            "aliases": [
              "театр",
              "тис"
            ],
            "popular": false
          },
          {
            "id": "gk-3-n-stairs-s",
            "floor": 3,
            "code": "Л2",
            "name": "Главная лестница",
            "category": "stairs",
            "x": 568,
            "y": 424,
            "w": 108,
            "h": 42,
            "doorNode": "n3-n-stairs-s",
            "description": "Главная парадная лестница к Спортивному залу (полуэтаж 3.5).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-gym",
            "floor": 3,
            "code": "СПОРТЗАЛ",
            "name": "Спортивный зал",
            "category": "hall",
            "x": 568,
            "y": 256,
            "w": 108,
            "h": 162,
            "doorNode": "n3-n-gym",
            "description": "Большой спортивный зал ПетрГУ (полуэтаж между 3 и 4 этажами).",
            "aliases": [
              "спортзал",
              "физра",
              "физкультура",
              "спорт"
            ],
            "popular": true,
            "mezzanine": true
          },
          {
            "id": "gk-3-n-stairs-m",
            "floor": 3,
            "code": "Л3",
            "name": "Лестница у столовой",
            "category": "stairs",
            "x": 568,
            "y": 220,
            "w": 44,
            "h": 32,
            "doorNode": "n3-n-stairs-m",
            "description": "Лестница Л3 (подъём со 2 этажа у столовой к 363–375 и 4–5 этажам).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-n-wc",
            "floor": 3,
            "code": "WC",
            "name": "Туалет (сев. крыло)",
            "category": "wc",
            "x": 568,
            "y": 198,
            "w": 42,
            "h": 20,
            "doorNode": "n3-n-stairs-m",
            "description": "Туалет в северном крыле 3 этажа.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-pgs",
            "floor": 3,
            "code": "ПГС",
            "name": "Деканат ПГС",
            "category": "admin",
            "x": 636,
            "y": 214,
            "w": 40,
            "h": 32,
            "doorNode": "n3-n-stairs-m",
            "description": "Деканат ПГС.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-363",
            "floor": 3,
            "code": "363",
            "name": "Каб. 363",
            "category": "room",
            "x": 636,
            "y": 192,
            "w": 40,
            "h": 20,
            "doorNode": "n3-n-mid",
            "description": "Кабинет 363.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-365",
            "floor": 3,
            "code": "365",
            "name": "Студ. профком",
            "category": "admin",
            "x": 636,
            "y": 170,
            "w": 40,
            "h": 20,
            "doorNode": "n3-n-mid",
            "description": "Студенческий профком (каб. 365).",
            "aliases": [
              "профком"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-367",
            "floor": 3,
            "code": "367",
            "name": "Аудитория 367",
            "category": "room",
            "x": 636,
            "y": 126,
            "w": 40,
            "h": 42,
            "doorNode": "n3-n-mid",
            "description": "Большая аудитория 367.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-366",
            "floor": 3,
            "code": "366",
            "name": "Каф. стр. констр.",
            "category": "admin",
            "x": 568,
            "y": 166,
            "w": 42,
            "h": 30,
            "doorNode": "n3-n-mid",
            "description": "Кафедра строительных конструкций.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-368",
            "floor": 3,
            "code": "368",
            "name": "Аудитория 368",
            "category": "room",
            "x": 568,
            "y": 124,
            "w": 42,
            "h": 40,
            "doorNode": "n3-n-mid",
            "description": "Учебная аудитория 368.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-370",
            "floor": 3,
            "code": "370",
            "name": "Комп. класс 370",
            "category": "lab",
            "x": 568,
            "y": 96,
            "w": 42,
            "h": 26,
            "doorNode": "n3-n-top",
            "description": "Компьютерный класс 370.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-372",
            "floor": 3,
            "code": "372",
            "name": "УМК САПР",
            "category": "lab",
            "x": 568,
            "y": 70,
            "w": 42,
            "h": 24,
            "doorNode": "n3-n-top",
            "description": "Учебно-методический класс САПР (372).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-371",
            "floor": 3,
            "code": "371",
            "name": "Комп. класс 371",
            "category": "lab",
            "x": 636,
            "y": 98,
            "w": 40,
            "h": 26,
            "doorNode": "n3-n-top",
            "description": "Компьютерный класс 371.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-373",
            "floor": 3,
            "code": "373",
            "name": "Комп. класс 373",
            "category": "lab",
            "x": 636,
            "y": 70,
            "w": 40,
            "h": 26,
            "doorNode": "n3-n-top",
            "description": "Компьютерный класс 373.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-375",
            "floor": 3,
            "code": "375",
            "name": "Инженеры КК",
            "category": "admin",
            "x": 636,
            "y": 44,
            "w": 40,
            "h": 24,
            "doorNode": "n3-n-top",
            "description": "Кабинет инженеров компьютерных классов.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-n-stairs-top",
            "floor": 3,
            "code": "Л3-с",
            "name": "Северная лестница",
            "category": "stairs",
            "x": 568,
            "y": 42,
            "w": 46,
            "h": 26,
            "doorNode": "n3-n-top",
            "description": "Северная лестница (2–5 этажи).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-3-361",
            "floor": 3,
            "code": "361",
            "name": "Аудитория 361",
            "category": "room",
            "x": 966,
            "y": 238,
            "w": 156,
            "h": 68,
            "doorNode": "n3-r-n2",
            "description": "Большая поточная аудитория 361 (163 м²).",
            "aliases": [
              "361",
              "поточная"
            ],
            "popular": true
          },
          {
            "id": "gk-3-r-wc",
            "floor": 3,
            "code": "WC",
            "name": "Туалет (3 этаж)",
            "category": "wc",
            "x": 966,
            "y": 380,
            "w": 50,
            "h": 42,
            "doorNode": "n3-r-n1",
            "description": "Туалет в правом крыле 3 этажа.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "gk-3-r-stairs",
            "floor": 3,
            "code": "Л4",
            "name": "Правая лестница",
            "category": "stairs",
            "x": 966,
            "y": 456,
            "w": 48,
            "h": 58,
            "doorNode": "n3-r-stairs",
            "description": "Лестница правого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-356",
            "floor": 3,
            "code": "356",
            "name": "Аудитория 356",
            "category": "room",
            "x": 1048,
            "y": 336,
            "w": 74,
            "h": 80,
            "doorNode": "n3-r-n1",
            "description": "Большая учебная аудитория 356.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-354a",
            "floor": 3,
            "code": "354а",
            "name": "Каб. 354а",
            "category": "room",
            "x": 1048,
            "y": 434,
            "w": 74,
            "h": 24,
            "doorNode": "n3-r-n1",
            "description": "Учебный кабинет 354а.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-352a",
            "floor": 3,
            "code": "352а",
            "name": "Демонстр. каб.",
            "category": "room",
            "x": 1048,
            "y": 460,
            "w": 74,
            "h": 28,
            "doorNode": "n3-r-junc",
            "description": "Демонстрационный кабинет 352а.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-352",
            "floor": 3,
            "code": "352",
            "name": "Аудитория 352",
            "category": "room",
            "x": 1048,
            "y": 490,
            "w": 74,
            "h": 82,
            "doorNode": "n3-r-junc",
            "description": "Большая учебная аудитория 352.",
            "aliases": [
              "352"
            ],
            "popular": true
          },
          {
            "id": "gk-3-350",
            "floor": 3,
            "code": "350",
            "name": "Лингафонный 350",
            "category": "lab",
            "x": 1048,
            "y": 574,
            "w": 74,
            "h": 58,
            "doorNode": "n3-r-s1",
            "description": "Лингафонный кабинет 350.",
            "aliases": [
              "лингафонный"
            ],
            "popular": false
          },
          {
            "id": "gk-3-348",
            "floor": 3,
            "code": "348",
            "name": "Лингафонный 348",
            "category": "lab",
            "x": 1048,
            "y": 634,
            "w": 74,
            "h": 72,
            "doorNode": "n3-r-s2",
            "description": "Лингафонный кабинет 348.",
            "aliases": [
              "лингафонный"
            ],
            "popular": false
          },
          {
            "id": "gk-3-355",
            "floor": 3,
            "code": "355",
            "name": "Аудитория 355",
            "category": "room",
            "x": 966,
            "y": 550,
            "w": 50,
            "h": 62,
            "doorNode": "n3-r-s1",
            "description": "Большая учебная аудитория 355.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-353",
            "floor": 3,
            "code": "353",
            "name": "Лингафонный 353",
            "category": "lab",
            "x": 966,
            "y": 614,
            "w": 50,
            "h": 36,
            "doorNode": "n3-r-s1",
            "description": "Лингафонный кабинет 353.",
            "aliases": [
              "лингафонный"
            ],
            "popular": false
          },
          {
            "id": "gk-3-351",
            "floor": 3,
            "code": "351",
            "name": "Учебный отдел",
            "category": "admin",
            "x": 966,
            "y": 652,
            "w": 50,
            "h": 22,
            "doorNode": "n3-r-s2",
            "description": "УМУ — Учебный отдел (351).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-3-r-stairs-s",
            "floor": 3,
            "code": "Л4-ю",
            "name": "Южная лестница",
            "category": "stairs",
            "x": 966,
            "y": 676,
            "w": 50,
            "h": 30,
            "doorNode": "n3-r-s2",
            "description": "Южная лестница правого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-310",
            "floor": 3,
            "code": "310",
            "name": "Каф. истории",
            "category": "admin",
            "x": 212,
            "y": 472,
            "w": 36,
            "h": 44,
            "doorNode": "n3-c1",
            "description": "ИИПСН — Кафедра отечественной истории.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-312",
            "floor": 3,
            "code": "312",
            "name": "Каб. ботаники",
            "category": "lab",
            "x": 250,
            "y": 472,
            "w": 44,
            "h": 44,
            "doorNode": "n3-c1",
            "description": "ИБЭАТ — Кабинет ботаники.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-314",
            "floor": 3,
            "code": "314",
            "name": "Физиол. раст.",
            "category": "lab",
            "x": 296,
            "y": 472,
            "w": 36,
            "h": 44,
            "doorNode": "n3-c2",
            "description": "ИБЭАТ — Лаборатория физиологии растений.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-316",
            "floor": 3,
            "code": "316",
            "name": "Зав. каф.",
            "category": "admin",
            "x": 334,
            "y": 472,
            "w": 24,
            "h": 44,
            "doorNode": "n3-c2",
            "description": "ИБЭАТ — Зав. кафедрой БФР.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-318",
            "floor": 3,
            "code": "318",
            "name": "Уч. каб. БФР",
            "category": "room",
            "x": 360,
            "y": 472,
            "w": 44,
            "h": 44,
            "doorNode": "n3-c3",
            "description": "ИБЭАТ — Учебный кабинет БФР.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-320",
            "floor": 3,
            "code": "320",
            "name": "Каб. 320",
            "category": "admin",
            "x": 406,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n3-c3",
            "description": "Советник при ректорате.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-322",
            "floor": 3,
            "code": "322",
            "name": "Лаб. ЗРАиЗ",
            "category": "lab",
            "x": 434,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n3-c3",
            "description": "ИБЭАТ — Лаборатория ЗРАиЗ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-324",
            "floor": 3,
            "code": "324",
            "name": "Лаборантская",
            "category": "lab",
            "x": 470,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n3-c4",
            "description": "ИБЭАТ — Лаборантская.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-326",
            "floor": 3,
            "code": "326",
            "name": "Профком сотр.",
            "category": "admin",
            "x": 498,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n3-c4",
            "description": "Профком сотрудников.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-л2-з",
            "floor": 3,
            "code": "Л2-з",
            "name": "Лестница",
            "category": "stairs",
            "x": 536,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n3-c-stairs-w",
            "description": "Центрально-западная лестница.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-328",
            "floor": 3,
            "code": "328",
            "name": "2-й отдел",
            "category": "admin",
            "x": 572,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n3-c-stairs-w",
            "description": "Второй отдел (воинский учёт).",
            "aliases": [
              "военкомат",
              "воинский учет",
              "2 отдел"
            ],
            "popular": true
          },
          {
            "id": "gk-cn-3-330а",
            "floor": 3,
            "code": "330а",
            "name": "Каф. истории",
            "category": "admin",
            "x": 656,
            "y": 472,
            "w": 32,
            "h": 44,
            "doorNode": "n3-c5",
            "description": "ИИПСН — Кафедра отечественной истории.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-330",
            "floor": 3,
            "code": "330",
            "name": "Директор ИФ",
            "category": "admin",
            "x": 690,
            "y": 472,
            "w": 30,
            "h": 44,
            "doorNode": "n3-c5",
            "description": "Директор Института филологии.",
            "aliases": [
              "филология",
              "иф"
            ],
            "popular": false
          },
          {
            "id": "gk-cn-3-332",
            "floor": 3,
            "code": "332",
            "name": "Лаб. почвовед.",
            "category": "lab",
            "x": 722,
            "y": 472,
            "w": 52,
            "h": 44,
            "doorNode": "n3-c5",
            "description": "ИБЭАТ — Лаборатория почвоведения.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-334",
            "floor": 3,
            "code": "334",
            "name": "Лаб. ЗРАиЗ",
            "category": "lab",
            "x": 776,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n3-c6",
            "description": "ИБЭАТ — Лаборантская.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-336",
            "floor": 3,
            "code": "336",
            "name": "Каф. ГФС",
            "category": "admin",
            "x": 804,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n3-c6",
            "description": "ИФ — Кабинет кафедры ГФС.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-338",
            "floor": 3,
            "code": "338",
            "name": "Каф. РКИ",
            "category": "admin",
            "x": 832,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n3-c6",
            "description": "ИФ — Кафедра РКИ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-340",
            "floor": 3,
            "code": "340",
            "name": "Герм. филол.",
            "category": "room",
            "x": 860,
            "y": 472,
            "w": 36,
            "h": 44,
            "doorNode": "n3-c7",
            "description": "ИФ — Германская филология и скандинавистика.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-342",
            "floor": 3,
            "code": "342",
            "name": "Уч. каб. 342",
            "category": "room",
            "x": 898,
            "y": 472,
            "w": 20,
            "h": 44,
            "doorNode": "n3-c7",
            "description": "Учебный кабинет 342.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-344",
            "floor": 3,
            "code": "344",
            "name": "Каф. БФР",
            "category": "admin",
            "x": 920,
            "y": 472,
            "w": 20,
            "h": 44,
            "doorNode": "n3-c7",
            "description": "ИБЭАТ — Кафедра БФР.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-3-346",
            "floor": 3,
            "code": "346",
            "name": "Гербарная",
            "category": "lab",
            "x": 942,
            "y": 472,
            "w": 22,
            "h": 44,
            "doorNode": "n3-r-stairs",
            "description": "ИБЭАТ — Гербарная.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-315",
            "floor": 3,
            "code": "315",
            "name": "Каф. журналист.",
            "category": "admin",
            "x": 212,
            "y": 546,
            "w": 42,
            "h": 46,
            "doorNode": "n3-c1",
            "description": "ИФ — Кафедра русской литературы и журналистики.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-317",
            "floor": 3,
            "code": "317",
            "name": "Каб. рус. яз.",
            "category": "room",
            "x": 256,
            "y": 546,
            "w": 48,
            "h": 46,
            "doorNode": "n3-c1",
            "description": "ИФ — Учебный кабинет русского языка.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-319",
            "floor": 3,
            "code": "319",
            "name": "Класс. филол.",
            "category": "admin",
            "x": 306,
            "y": 546,
            "w": 28,
            "h": 46,
            "doorNode": "n3-c2",
            "description": "ИФ — Кафедра классической филологии.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-321",
            "floor": 3,
            "code": "321",
            "name": "Лаб. ботаники",
            "category": "lab",
            "x": 336,
            "y": 546,
            "w": 40,
            "h": 46,
            "doorNode": "n3-c2",
            "description": "ИБЭАТ — Лаборатория ботаники.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-323–327",
            "floor": 3,
            "code": "323–327",
            "name": "Каф. рус. яз.",
            "category": "admin",
            "x": 378,
            "y": 546,
            "w": 54,
            "h": 46,
            "doorNode": "n3-c3",
            "description": "ИФ — Кафедра русского языка (323, 325, 327).",
            "aliases": [
              "323",
              "325",
              "327"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-3-329",
            "floor": 3,
            "code": "329",
            "name": "Лаб. физиол.",
            "category": "lab",
            "x": 434,
            "y": 546,
            "w": 62,
            "h": 46,
            "doorNode": "n3-c4",
            "description": "ИБЭАТ — Практикум по физиологии растений.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-331",
            "floor": 3,
            "code": "331",
            "name": "Почвоведение",
            "category": "lab",
            "x": 498,
            "y": 546,
            "w": 42,
            "h": 46,
            "doorNode": "n3-c4",
            "description": "ИБЭАТ — Почвоведение и метеорология.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-333",
            "floor": 3,
            "code": "333",
            "name": "Учёный совет",
            "category": "admin",
            "x": 542,
            "y": 546,
            "w": 32,
            "h": 46,
            "doorNode": "n3-c-stairs-w",
            "description": "УНИ — Учёный совет.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-335",
            "floor": 3,
            "code": "335",
            "name": "Дирекция ИФ",
            "category": "admin",
            "x": 576,
            "y": 546,
            "w": 46,
            "h": 46,
            "doorNode": "n3-c-lobby",
            "description": "Дирекция Института филологии (ИФ).",
            "aliases": [
              "иф",
              "филология",
              "деканат",
              "дирекция"
            ],
            "popular": true
          },
          {
            "id": "gk-cs-3-337",
            "floor": 3,
            "code": "337",
            "name": "Комп. класс",
            "category": "lab",
            "x": 624,
            "y": 546,
            "w": 56,
            "h": 46,
            "doorNode": "n3-c-lobby",
            "description": "Компьютерный класс 337.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-3-339",
            "floor": 3,
            "code": "339",
            "name": "Лаборантская",
            "category": "lab",
            "x": 682,
            "y": 546,
            "w": 28,
            "h": 46,
            "doorNode": "n3-c5",
            "description": "ИБЭАТ — Лаборантская.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-341",
            "floor": 3,
            "code": "341",
            "name": "Комп. класс",
            "category": "lab",
            "x": 712,
            "y": 546,
            "w": 58,
            "h": 46,
            "doorNode": "n3-c5",
            "description": "Компьютерный класс 341.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-3-343",
            "floor": 3,
            "code": "343",
            "name": "Бух. профкома",
            "category": "admin",
            "x": 772,
            "y": 546,
            "w": 32,
            "h": 46,
            "doorNode": "n3-c6",
            "description": "Бухгалтерия профкома обучающихся.",
            "aliases": [
              "профком"
            ],
            "popular": false
          },
          {
            "id": "gk-cs-3-345",
            "floor": 3,
            "code": "345",
            "name": "Каб. 345",
            "category": "room",
            "x": 806,
            "y": 546,
            "w": 28,
            "h": 46,
            "doorNode": "n3-c6",
            "description": "Учебный кабинет 345.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-3-347",
            "floor": 3,
            "code": "347",
            "name": "Аудитория 347",
            "category": "room",
            "x": 836,
            "y": 546,
            "w": 78,
            "h": 46,
            "doorNode": "n3-c7",
            "description": "Большая учебная аудитория 347.",
            "aliases": [
              "347"
            ],
            "popular": true
          }
        ],
        "footprintPaths": [
          "M 60 250 H 210 V 598 H 60 Z",
          "M 208 468 H 964 V 598 H 208 Z",
          "M 562 36 H 682 V 470 H 562 Z",
          "M 960 232 H 1128 V 712 H 960 Z"
        ]
      },
      "4": {
        "id": 4,
        "shortLabel": "4",
        "label": "4 этаж",
        "subtitle": "Аудитории 401–465, комп. класс 435, кафедры ИИПСН, ИБЭАТ, ИМИТ и физвоспитания",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 60,
            "y": 250,
            "w": 150,
            "h": 348
          },
          {
            "x": 208,
            "y": 468,
            "w": 756,
            "h": 130
          },
          {
            "x": 562,
            "y": 34,
            "w": 120,
            "h": 222
          },
          {
            "x": 562,
            "y": 392,
            "w": 120,
            "h": 78
          },
          {
            "x": 960,
            "y": 452,
            "w": 168,
            "h": 146
          }
        ],
        "corridors": [
          {
            "x": 120,
            "y": 256,
            "w": 26,
            "h": 284
          },
          {
            "x": 120,
            "y": 518,
            "w": 924,
            "h": 26
          },
          {
            "x": 612,
            "y": 44,
            "w": 22,
            "h": 208
          },
          {
            "x": 612,
            "y": 396,
            "w": 22,
            "h": 126
          },
          {
            "x": 1018,
            "y": 472,
            "w": 26,
            "h": 120
          }
        ],
        "wingLabels": [
          {
            "x": 135,
            "y": 236,
            "text": "Левое крыло (401–407)"
          },
          {
            "x": 622,
            "y": 12,
            "text": "Северное крыло · вход у столовой"
          },
          {
            "x": 622,
            "y": 324,
            "text": "Второй свет (над спортзалом)"
          },
          {
            "x": 1044,
            "y": 438,
            "text": "Правое крыло (450, 450а)"
          },
          {
            "x": 622,
            "y": 626,
            "text": "Главный фасад · пр. Ленина, 33"
          }
        ],
        "places": [
          {
            "id": "gk-4-401",
            "floor": 4,
            "code": "401",
            "name": "Аудитория 401",
            "category": "room",
            "x": 66,
            "y": 256,
            "w": 52,
            "h": 74,
            "doorNode": "n4-l-top",
            "description": "Большая учебная аудитория 401.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-403",
            "floor": 4,
            "code": "403",
            "name": "Аудитория 403",
            "category": "room",
            "x": 66,
            "y": 332,
            "w": 52,
            "h": 62,
            "doorNode": "n4-l-mid",
            "description": "Учебная аудитория 403.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-405",
            "floor": 4,
            "code": "405",
            "name": "Аудитория 405",
            "category": "room",
            "x": 66,
            "y": 396,
            "w": 52,
            "h": 68,
            "doorNode": "n4-l-stairs",
            "description": "Учебная аудитория 405.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-l-stairs-top",
            "floor": 4,
            "code": "Л",
            "name": "Запасная лестница",
            "category": "stairs",
            "x": 148,
            "y": 256,
            "w": 56,
            "h": 26,
            "doorNode": "n4-l-top",
            "description": "Северная лестница левого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-402",
            "floor": 4,
            "code": "402",
            "name": "Аудитория 402",
            "category": "room",
            "x": 148,
            "y": 284,
            "w": 56,
            "h": 26,
            "doorNode": "n4-l-top",
            "description": "Учебная аудитория 402.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-404",
            "floor": 4,
            "code": "404",
            "name": "Аудитория 404",
            "category": "room",
            "x": 148,
            "y": 312,
            "w": 56,
            "h": 52,
            "doorNode": "n4-l-mid",
            "description": "Учебная аудитория 404.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-406",
            "floor": 4,
            "code": "406",
            "name": "Издательство",
            "category": "admin",
            "x": 148,
            "y": 366,
            "w": 56,
            "h": 18,
            "doorNode": "n4-l-mid",
            "description": "Издательство ПетрГУ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-408",
            "floor": 4,
            "code": "408",
            "name": "Издательство",
            "category": "admin",
            "x": 148,
            "y": 386,
            "w": 56,
            "h": 18,
            "doorNode": "n4-l-stairs",
            "description": "Издательство ПетрГУ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-l-stairs",
            "floor": 4,
            "code": "Л1",
            "name": "Левая лестница",
            "category": "stairs",
            "x": 148,
            "y": 406,
            "w": 56,
            "h": 60,
            "doorNode": "n4-l-stairs",
            "description": "Основная лестница левого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-407a",
            "floor": 4,
            "code": "407а",
            "name": "Аудитория 407а",
            "category": "room",
            "x": 66,
            "y": 546,
            "w": 56,
            "h": 46,
            "doorNode": "n4-l-junc",
            "description": "Учебная аудитория 407а.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-407",
            "floor": 4,
            "code": "407",
            "name": "Аудитория 407",
            "category": "room",
            "x": 124,
            "y": 546,
            "w": 82,
            "h": 46,
            "doorNode": "n4-l-junc",
            "description": "Большая учебная аудитория 407.",
            "aliases": [
              "407"
            ],
            "popular": true
          },
          {
            "id": "gk-4-n-stairs-s",
            "floor": 4,
            "code": "Л2",
            "name": "Главная лестница",
            "category": "stairs",
            "x": 568,
            "y": 428,
            "w": 108,
            "h": 38,
            "doorNode": "n4-n-stairs-s",
            "description": "Главная парадная лестница (4 этаж).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-451",
            "floor": 4,
            "code": "451",
            "name": "Каф. физвосп.",
            "category": "admin",
            "x": 568,
            "y": 396,
            "w": 42,
            "h": 30,
            "doorNode": "n4-n-fiz",
            "description": "Кафедра физического воспитания (451).",
            "aliases": [
              "физра",
              "спорт"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-452",
            "floor": 4,
            "code": "452",
            "name": "Каф. физвосп.",
            "category": "admin",
            "x": 636,
            "y": 396,
            "w": 40,
            "h": 30,
            "doorNode": "n4-n-fiz",
            "description": "Кафедра физического воспитания (452).",
            "aliases": [
              "физра",
              "спорт"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-n-stairs-m",
            "floor": 4,
            "code": "Л3",
            "name": "Лестница у столовой",
            "category": "stairs",
            "x": 568,
            "y": 222,
            "w": 44,
            "h": 30,
            "doorNode": "n4-n-stairs-m",
            "description": "Лестница Л3 (со 2 этажа у столовой; подъём на 5 этаж).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-n-wc-s",
            "floor": 4,
            "code": "WC",
            "name": "Туалет (юж.)",
            "category": "wc",
            "x": 568,
            "y": 200,
            "w": 42,
            "h": 20,
            "doorNode": "n4-n-stairs-m",
            "description": "Туалет в северном крыле 4 этажа.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-453",
            "floor": 4,
            "code": "453",
            "name": "Каб. 453",
            "category": "admin",
            "x": 636,
            "y": 226,
            "w": 40,
            "h": 24,
            "doorNode": "n4-n-stairs-m",
            "description": "Редакция журнала «Принципы экологии».",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-455",
            "floor": 4,
            "code": "455",
            "name": "Каф. ЗРАиЗ",
            "category": "admin",
            "x": 636,
            "y": 204,
            "w": 40,
            "h": 20,
            "doorNode": "n4-n-stairs-m",
            "description": "ИБЭАТ — Кафедра ЗРАиЗ.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-457",
            "floor": 4,
            "code": "457",
            "name": "ИБЭАТ 457",
            "category": "admin",
            "x": 636,
            "y": 184,
            "w": 40,
            "h": 18,
            "doorNode": "n4-n-mid",
            "description": "ИБЭАТ — Кабинет 457.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-459",
            "floor": 4,
            "code": "459",
            "name": "КЦ ИБЭАТ",
            "category": "admin",
            "x": 636,
            "y": 164,
            "w": 40,
            "h": 18,
            "doorNode": "n4-n-mid",
            "description": "Консультационный центр ИБЭАТ.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-461",
            "floor": 4,
            "code": "461",
            "name": "Аудитория 461",
            "category": "room",
            "x": 636,
            "y": 120,
            "w": 40,
            "h": 42,
            "doorNode": "n4-n-mid",
            "description": "Большая аудитория 461.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-463",
            "floor": 4,
            "code": "463",
            "name": "Каф. зоологии",
            "category": "admin",
            "x": 636,
            "y": 100,
            "w": 40,
            "h": 18,
            "doorNode": "n4-n-top",
            "description": "ИБЭАТ — Кафедра зоологии и экологии.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-465",
            "floor": 4,
            "code": "465",
            "name": "Аудитория 465",
            "category": "room",
            "x": 636,
            "y": 76,
            "w": 40,
            "h": 22,
            "doorNode": "n4-n-top",
            "description": "Учебная аудитория 465.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-467",
            "floor": 4,
            "code": "467",
            "name": "Каф. водоснабж.",
            "category": "admin",
            "x": 636,
            "y": 56,
            "w": 40,
            "h": 18,
            "doorNode": "n4-n-top",
            "description": "Кафедра водоснабжения и гидравлики.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-n-wc-n",
            "floor": 4,
            "code": "WC",
            "name": "Туалет (сев.)",
            "category": "wc",
            "x": 636,
            "y": 38,
            "w": 40,
            "h": 16,
            "doorNode": "n4-n-top",
            "description": "Туалет в северной части 4 этажа.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-459a",
            "floor": 4,
            "code": "459а",
            "name": "Каф. ОТД",
            "category": "admin",
            "x": 568,
            "y": 170,
            "w": 42,
            "h": 28,
            "doorNode": "n4-n-mid",
            "description": "ИБЭАТ — Кафедра общетехнических дисциплин.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-456",
            "floor": 4,
            "code": "456",
            "name": "КЦ ИБЭАТ",
            "category": "admin",
            "x": 568,
            "y": 146,
            "w": 42,
            "h": 22,
            "doorNode": "n4-n-mid",
            "description": "Консультационный центр ИБЭАТ (456, 458).",
            "aliases": [
              "458"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-460",
            "floor": 4,
            "code": "460",
            "name": "Аудитория 460",
            "category": "room",
            "x": 568,
            "y": 106,
            "w": 42,
            "h": 38,
            "doorNode": "n4-n-mid",
            "description": "Учебная аудитория 460.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-462",
            "floor": 4,
            "code": "462",
            "name": "Практ. зоологии",
            "category": "lab",
            "x": 568,
            "y": 70,
            "w": 42,
            "h": 34,
            "doorNode": "n4-n-top",
            "description": "ИБЭАТ — Практикум по зоологии.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-n-stairs-top",
            "floor": 4,
            "code": "Л3-с",
            "name": "Северная лестница",
            "category": "stairs",
            "x": 568,
            "y": 40,
            "w": 46,
            "h": 26,
            "doorNode": "n4-n-top",
            "description": "Северная лестница (связь 2–5 этажей).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-4-r-stairs",
            "floor": 4,
            "code": "Л4",
            "name": "Правая лестница",
            "category": "stairs",
            "x": 966,
            "y": 456,
            "w": 48,
            "h": 58,
            "doorNode": "n4-r-stairs",
            "description": "Лестница правого крыла.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-4-450",
            "floor": 4,
            "code": "450",
            "name": "Аудитория 450",
            "category": "room",
            "x": 1046,
            "y": 472,
            "w": 76,
            "h": 62,
            "doorNode": "n4-r-junc",
            "description": "Большая учебная аудитория 450.",
            "aliases": [
              "450"
            ],
            "popular": true
          },
          {
            "id": "gk-4-450a",
            "floor": 4,
            "code": "450а",
            "name": "Аудитория 450а",
            "category": "room",
            "x": 1046,
            "y": 536,
            "w": 76,
            "h": 56,
            "doorNode": "n4-r-junc",
            "description": "Учебная аудитория 450а.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-410",
            "floor": 4,
            "code": "410",
            "name": "Заруб. история",
            "category": "admin",
            "x": 212,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n4-c1",
            "description": "ИИПСН — Кафедра зарубежной истории.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-412",
            "floor": 4,
            "code": "412",
            "name": "Аудитория 412",
            "category": "room",
            "x": 248,
            "y": 472,
            "w": 44,
            "h": 44,
            "doorNode": "n4-c1",
            "description": "Учебная аудитория 412.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-414",
            "floor": 4,
            "code": "414",
            "name": "Ист. Финл.",
            "category": "admin",
            "x": 294,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n4-c2",
            "description": "ИИПСН — История Финляндии и Скандинавии.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-416",
            "floor": 4,
            "code": "416",
            "name": "Аудитория 416",
            "category": "room",
            "x": 322,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n4-c2",
            "description": "Учебная аудитория 416.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-418",
            "floor": 4,
            "code": "418",
            "name": "Аудитория 418",
            "category": "room",
            "x": 358,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n4-c2",
            "description": "Учебная аудитория 418.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-420",
            "floor": 4,
            "code": "420",
            "name": "Аудитория 420",
            "category": "room",
            "x": 386,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n4-c3",
            "description": "Учебная аудитория 420.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-422",
            "floor": 4,
            "code": "422",
            "name": "Неорг. химия",
            "category": "admin",
            "x": 414,
            "y": 472,
            "w": 28,
            "h": 44,
            "doorNode": "n4-c3",
            "description": "ИБЭАТ — Кафедра неорганической химии.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-424",
            "floor": 4,
            "code": "424",
            "name": "Аудитория 424",
            "category": "room",
            "x": 444,
            "y": 472,
            "w": 46,
            "h": 44,
            "doorNode": "n4-c4",
            "description": "Учебная аудитория 424.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-426",
            "floor": 4,
            "code": "426",
            "name": "Издательство",
            "category": "admin",
            "x": 492,
            "y": 472,
            "w": 30,
            "h": 44,
            "doorNode": "n4-c4",
            "description": "Кабинет издательства.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-л2-з",
            "floor": 4,
            "code": "Л2-з",
            "name": "Лестница",
            "category": "stairs",
            "x": 536,
            "y": 472,
            "w": 34,
            "h": 44,
            "doorNode": "n4-c-stairs-w",
            "description": "Центрально-западная лестница.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-430",
            "floor": 4,
            "code": "430",
            "name": "ООУИК",
            "category": "admin",
            "x": 572,
            "y": 472,
            "w": 26,
            "h": 44,
            "doorNode": "n4-c-stairs-w",
            "description": "ИПУ — ООУИК.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-430б",
            "floor": 4,
            "code": "430б",
            "name": "Каф. ТМОМ",
            "category": "admin",
            "x": 600,
            "y": 472,
            "w": 32,
            "h": 44,
            "doorNode": "n4-c-lobby",
            "description": "ИМИТ — Кафедра ТМОМ и ИКТ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-430а-432",
            "floor": 4,
            "code": "430а/432",
            "name": "Подгот. фак.",
            "category": "admin",
            "x": 656,
            "y": 472,
            "w": 54,
            "h": 44,
            "doorNode": "n4-c5",
            "description": "Подготовительный факультет (430а, 432).",
            "aliases": [
              "430а",
              "432"
            ],
            "popular": false
          },
          {
            "id": "gk-cn-4-434",
            "floor": 4,
            "code": "434",
            "name": "Аудитория 434",
            "category": "room",
            "x": 712,
            "y": 472,
            "w": 54,
            "h": 44,
            "doorNode": "n4-c5",
            "description": "Большая учебная аудитория 434.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-436",
            "floor": 4,
            "code": "436",
            "name": "Растениевод.",
            "category": "lab",
            "x": 768,
            "y": 472,
            "w": 42,
            "h": 44,
            "doorNode": "n4-c6",
            "description": "ИБЭАТ — Кабинет растениеводства.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-438",
            "floor": 4,
            "code": "438",
            "name": "Генетика",
            "category": "lab",
            "x": 812,
            "y": 472,
            "w": 42,
            "h": 44,
            "doorNode": "n4-c6",
            "description": "ИБЭАТ — Кабинет генетики.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-440",
            "floor": 4,
            "code": "440",
            "name": "Преп. ЗРАиЗ",
            "category": "admin",
            "x": 856,
            "y": 472,
            "w": 38,
            "h": 44,
            "doorNode": "n4-c7",
            "description": "ИБЭАТ — Преподавательская.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-442",
            "floor": 4,
            "code": "442",
            "name": "Творч. колл.",
            "category": "hall",
            "x": 896,
            "y": 472,
            "w": 22,
            "h": 44,
            "doorNode": "n4-c7",
            "description": "Творческий коллектив ПетрГУ.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-444",
            "floor": 4,
            "code": "444",
            "name": "Аудитория 444",
            "category": "room",
            "x": 920,
            "y": 472,
            "w": 20,
            "h": 44,
            "doorNode": "n4-c7",
            "description": "Учебная аудитория 444.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cn-4-446",
            "floor": 4,
            "code": "446",
            "name": "Физиол. раст.",
            "category": "lab",
            "x": 942,
            "y": 472,
            "w": 22,
            "h": 44,
            "doorNode": "n4-r-stairs",
            "description": "ИБЭАТ — Лаборатория физиологии растений.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-409",
            "floor": 4,
            "code": "409",
            "name": "Класс. филол.",
            "category": "admin",
            "x": 212,
            "y": 546,
            "w": 28,
            "h": 46,
            "doorNode": "n4-c1",
            "description": "ИФ — Кафедра классической филологии.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-411",
            "floor": 4,
            "code": "411",
            "name": "Аудитория 411",
            "category": "room",
            "x": 242,
            "y": 546,
            "w": 54,
            "h": 46,
            "doorNode": "n4-c1",
            "description": "Большая учебная аудитория 411.",
            "aliases": [
              "411"
            ],
            "popular": true
          },
          {
            "id": "gk-cs-4-413",
            "floor": 4,
            "code": "413",
            "name": "Каф. ЗИП и МО",
            "category": "admin",
            "x": 298,
            "y": 546,
            "w": 28,
            "h": 46,
            "doorNode": "n4-c2",
            "description": "ИИПСН — Политология и МО.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-415",
            "floor": 4,
            "code": "415",
            "name": "Ауд. (химия)",
            "category": "lab",
            "x": 328,
            "y": 546,
            "w": 38,
            "h": 46,
            "doorNode": "n4-c2",
            "description": "Учебная аудитория (химия).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-417",
            "floor": 4,
            "code": "417",
            "name": "Соц. и ист.",
            "category": "admin",
            "x": 368,
            "y": 546,
            "w": 66,
            "h": 46,
            "doorNode": "n4-c3",
            "description": "ИИПСН — Кафедры истории и социологии.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-423",
            "floor": 4,
            "code": "423",
            "name": "Класс. филол.",
            "category": "room",
            "x": 458,
            "y": 546,
            "w": 32,
            "h": 46,
            "doorNode": "n4-c4",
            "description": "ИФ — Кабинет классической филологии.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-425",
            "floor": 4,
            "code": "425",
            "name": "Аудитория 425",
            "category": "room",
            "x": 492,
            "y": 546,
            "w": 30,
            "h": 46,
            "doorNode": "n4-c4",
            "description": "Учебная аудитория 425.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-427",
            "floor": 4,
            "code": "427",
            "name": "Аудитория 427",
            "category": "room",
            "x": 524,
            "y": 546,
            "w": 68,
            "h": 46,
            "doorNode": "n4-c-stairs-w",
            "description": "Большая учебная аудитория 427.",
            "aliases": [
              "427"
            ],
            "popular": true
          },
          {
            "id": "gk-cs-4-429",
            "floor": 4,
            "code": "429",
            "name": "Аудитория 429",
            "category": "room",
            "x": 594,
            "y": 546,
            "w": 56,
            "h": 46,
            "doorNode": "n4-c-lobby",
            "description": "Большая учебная аудитория 429.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-431",
            "floor": 4,
            "code": "431",
            "name": "Аудитория 431",
            "category": "room",
            "x": 652,
            "y": 546,
            "w": 46,
            "h": 46,
            "doorNode": "n4-c5",
            "description": "Учебная аудитория 431.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-433",
            "floor": 4,
            "code": "433",
            "name": "План. НИР",
            "category": "admin",
            "x": 700,
            "y": 546,
            "w": 30,
            "h": 46,
            "doorNode": "n4-c5",
            "description": "УНИ — Отдел планирования НИР.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "gk-cs-4-435",
            "floor": 4,
            "code": "435",
            "name": "Комп. класс",
            "category": "lab",
            "x": 732,
            "y": 546,
            "w": 62,
            "h": 46,
            "doorNode": "n4-c6",
            "description": "Компьютерный класс 435.",
            "aliases": [
              "компьютерный класс"
            ],
            "popular": true
          },
          {
            "id": "gk-cs-4-437",
            "floor": 4,
            "code": "437",
            "name": "Аудитория 437",
            "category": "room",
            "x": 796,
            "y": 546,
            "w": 66,
            "h": 46,
            "doorNode": "n4-c6",
            "description": "Большая учебная аудитория 437.",
            "aliases": [],
            "popular": false
          }
        ],
        "footprintPaths": [
          "M 60 250 H 210 V 598 H 60 Z",
          "M 208 468 H 964 V 598 H 208 Z",
          "M 562 34 H 682 V 256 H 562 Z",
          "M 562 392 H 682 V 470 H 562 Z",
          "M 960 452 H 1128 V 598 H 960 Z"
        ]
      },
      "5": {
        "id": 5,
        "shortLabel": "5",
        "label": "5 этаж",
        "subtitle": "Северное крыло (ИБЭАТ): аудитории 504, 508, 509, музей ИБЭАТ 505, лаборатории 503–507",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 562,
            "y": 36,
            "w": 120,
            "h": 226
          }
        ],
        "corridors": [
          {
            "x": 612,
            "y": 46,
            "w": 22,
            "h": 210
          }
        ],
        "wingLabels": [
          {
            "x": 622,
            "y": 14,
            "text": "5 этаж · Северное крыло (ИБЭАТ)"
          },
          {
            "x": 622,
            "y": 288,
            "text": "Подъём от столовой по лестнице"
          }
        ],
        "places": [
          {
            "id": "gk-5-n-stairs-top",
            "floor": 5,
            "code": "Л3-с",
            "name": "Северная лестница",
            "category": "stairs",
            "x": 568,
            "y": 42,
            "w": 44,
            "h": 28,
            "doorNode": "n5-n-top",
            "description": "Северная лестница (спуск на 4–2 этажи).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-n-wc-n",
            "floor": 5,
            "code": "WC",
            "name": "Туалет (сев.)",
            "category": "wc",
            "x": 636,
            "y": 42,
            "w": 40,
            "h": 22,
            "doorNode": "n5-n-top",
            "description": "Туалет на 5 этаже (север).",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-508",
            "floor": 5,
            "code": "508",
            "name": "Аудитория 508",
            "category": "room",
            "x": 568,
            "y": 74,
            "w": 42,
            "h": 40,
            "doorNode": "n5-n-top",
            "description": "Учебная аудитория 508.",
            "aliases": [
              "508"
            ],
            "popular": true,
            "mezzanine": true
          },
          {
            "id": "gk-5-509",
            "floor": 5,
            "code": "509",
            "name": "Аудитория 509",
            "category": "room",
            "x": 636,
            "y": 66,
            "w": 40,
            "h": 48,
            "doorNode": "n5-n-top",
            "description": "Большая учебная аудитория 509.",
            "aliases": [
              "509"
            ],
            "popular": true,
            "mezzanine": true
          },
          {
            "id": "gk-5-506",
            "floor": 5,
            "code": "506",
            "name": "Лаб. ЗРАиЗ",
            "category": "lab",
            "x": 568,
            "y": 116,
            "w": 42,
            "h": 36,
            "doorNode": "n5-n-mid",
            "description": "ИБЭАТ — Лаборатория ЗРАиЗ.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-505",
            "floor": 5,
            "code": "505",
            "name": "Музей ИБЭАТ",
            "category": "hall",
            "x": 636,
            "y": 116,
            "w": 40,
            "h": 46,
            "doorNode": "n5-n-mid",
            "description": "Музей ИБЭАТ.",
            "aliases": [
              "музей",
              "ибэат"
            ],
            "popular": true,
            "mezzanine": true
          },
          {
            "id": "gk-5-504",
            "floor": 5,
            "code": "504",
            "name": "Аудитория 504",
            "category": "room",
            "x": 568,
            "y": 154,
            "w": 42,
            "h": 34,
            "doorNode": "n5-n-mid",
            "description": "Учебная аудитория 504.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-507",
            "floor": 5,
            "code": "507",
            "name": "Лаб. ЗРАиЗ",
            "category": "lab",
            "x": 636,
            "y": 164,
            "w": 40,
            "h": 34,
            "doorNode": "n5-n-mid",
            "description": "ИБЭАТ — Лаборатория ЗРАиЗ.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-504a",
            "floor": 5,
            "code": "504а",
            "name": "Лаб. ЗРАиЗ",
            "category": "lab",
            "x": 568,
            "y": 190,
            "w": 42,
            "h": 22,
            "doorNode": "n5-n-stairs-m",
            "description": "ИБЭАТ — Лаборатория ЗРАиЗ.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-503",
            "floor": 5,
            "code": "503",
            "name": "Лаб. ЗРАиЗ",
            "category": "lab",
            "x": 636,
            "y": 200,
            "w": 40,
            "h": 28,
            "doorNode": "n5-n-stairs-m",
            "description": "ИБЭАТ — Лаборатория ЗРАиЗ.",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-n-wc-s",
            "floor": 5,
            "code": "WC",
            "name": "Туалет (юж.)",
            "category": "wc",
            "x": 568,
            "y": 214,
            "w": 42,
            "h": 16,
            "doorNode": "n5-n-stairs-m",
            "description": "Туалет на 5 этаже (юг).",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": false,
            "mezzanine": true
          },
          {
            "id": "gk-5-n-stairs-m",
            "floor": 5,
            "code": "Л3",
            "name": "Лестница у столовой",
            "category": "stairs",
            "x": 568,
            "y": 232,
            "w": 44,
            "h": 24,
            "doorNode": "n5-n-stairs-m",
            "description": "Лестница Л3 (спуск на 4–2 этажи к столовой).",
            "aliases": [],
            "popular": false,
            "mezzanine": true
          }
        ],
        "footprintPaths": [
          "M 562 36 H 682 V 262 H 562 Z"
        ]
      }
    },
    "graph": {
      "nodes": {
        "n1-l-top": {
          "id": "n1-l-top",
          "floor": 1,
          "x": 133,
          "y": 270,
          "stairLabel": "лестница в конце левого крыла"
        },
        "n1-l-mid": {
          "id": "n1-l-mid",
          "floor": 1,
          "x": 133,
          "y": 355
        },
        "n1-l-stairs": {
          "id": "n1-l-stairs",
          "floor": 1,
          "x": 133,
          "y": 440,
          "stairLabel": "левая лестница"
        },
        "n1-l-junc": {
          "id": "n1-l-junc",
          "floor": 1,
          "x": 133,
          "y": 531
        },
        "n1-l-hall": {
          "id": "n1-l-hall",
          "floor": 1,
          "x": 150,
          "y": 595
        },
        "n1-c1": {
          "id": "n1-c1",
          "floor": 1,
          "x": 260,
          "y": 531
        },
        "n1-c2": {
          "id": "n1-c2",
          "floor": 1,
          "x": 340,
          "y": 531
        },
        "n1-c3": {
          "id": "n1-c3",
          "floor": 1,
          "x": 420,
          "y": 531
        },
        "n1-c4": {
          "id": "n1-c4",
          "floor": 1,
          "x": 500,
          "y": 531
        },
        "n1-c-stairs-w": {
          "id": "n1-c-stairs-w",
          "floor": 1,
          "x": 556,
          "y": 531,
          "stairLabel": "лестница в центре коридора"
        },
        "n1-c-lobby": {
          "id": "n1-c-lobby",
          "floor": 1,
          "x": 623,
          "y": 531,
          "stairLabel": "главная лестница"
        },
        "n1-r-stairs": {
          "id": "n1-r-stairs",
          "floor": 1,
          "x": 988,
          "y": 485,
          "stairLabel": "правая лестница"
        },
        "n1-r-n1": {
          "id": "n1-r-n1",
          "floor": 1,
          "x": 1031,
          "y": 410
        },
        "n1-r-n2": {
          "id": "n1-r-n2",
          "floor": 1,
          "x": 1031,
          "y": 310
        },
        "n1-n-stairs-s": {
          "id": "n1-n-stairs-s",
          "floor": 1,
          "x": 623,
          "y": 446,
          "stairLabel": "главная лестница"
        },
        "n1-n-1": {
          "id": "n1-n-1",
          "floor": 1,
          "x": 623,
          "y": 370
        },
        "n1-n-2": {
          "id": "n1-n-2",
          "floor": 1,
          "x": 623,
          "y": 290
        },
        "n1-n-3": {
          "id": "n1-n-3",
          "floor": 1,
          "x": 623,
          "y": 175
        },
        "n2-l-top": {
          "id": "n2-l-top",
          "floor": 2,
          "x": 133,
          "y": 270,
          "stairLabel": "лестница в конце левого крыла"
        },
        "n2-l-mid": {
          "id": "n2-l-mid",
          "floor": 2,
          "x": 133,
          "y": 355
        },
        "n2-l-stairs": {
          "id": "n2-l-stairs",
          "floor": 2,
          "x": 133,
          "y": 440,
          "stairLabel": "левая лестница"
        },
        "n2-l-junc": {
          "id": "n2-l-junc",
          "floor": 2,
          "x": 133,
          "y": 531
        },
        "n2-l-hall": {
          "id": "n2-l-hall",
          "floor": 2,
          "x": 150,
          "y": 595
        },
        "n2-c1": {
          "id": "n2-c1",
          "floor": 2,
          "x": 260,
          "y": 531
        },
        "n2-c2": {
          "id": "n2-c2",
          "floor": 2,
          "x": 340,
          "y": 531
        },
        "n2-c3": {
          "id": "n2-c3",
          "floor": 2,
          "x": 420,
          "y": 531
        },
        "n2-c4": {
          "id": "n2-c4",
          "floor": 2,
          "x": 500,
          "y": 531
        },
        "n2-c-stairs-w": {
          "id": "n2-c-stairs-w",
          "floor": 2,
          "x": 556,
          "y": 531,
          "stairLabel": "лестница в центре коридора"
        },
        "n2-c-lobby": {
          "id": "n2-c-lobby",
          "floor": 2,
          "x": 623,
          "y": 531,
          "stairLabel": "главная лестница"
        },
        "n2-c5": {
          "id": "n2-c5",
          "floor": 2,
          "x": 710,
          "y": 531
        },
        "n2-c6": {
          "id": "n2-c6",
          "floor": 2,
          "x": 800,
          "y": 531
        },
        "n2-c7": {
          "id": "n2-c7",
          "floor": 2,
          "x": 890,
          "y": 531
        },
        "n2-r-stairs": {
          "id": "n2-r-stairs",
          "floor": 2,
          "x": 988,
          "y": 531,
          "stairLabel": "правая лестница"
        },
        "n2-r-junc": {
          "id": "n2-r-junc",
          "floor": 2,
          "x": 1031,
          "y": 531
        },
        "n2-n-stairs-s": {
          "id": "n2-n-stairs-s",
          "floor": 2,
          "x": 623,
          "y": 446,
          "stairLabel": "главная лестница"
        },
        "n2-n-1": {
          "id": "n2-n-1",
          "floor": 2,
          "x": 623,
          "y": 370
        },
        "n2-n-2": {
          "id": "n2-n-2",
          "floor": 2,
          "x": 623,
          "y": 290
        },
        "n2-n-stairs-m": {
          "id": "n2-n-stairs-m",
          "floor": 2,
          "x": 623,
          "y": 232,
          "stairLabel": "лестница у столовой"
        },
        "n2-n-3": {
          "id": "n2-n-3",
          "floor": 2,
          "x": 623,
          "y": 155
        },
        "n2-r-n1": {
          "id": "n2-r-n1",
          "floor": 2,
          "x": 1031,
          "y": 410
        },
        "n2-r-n2": {
          "id": "n2-r-n2",
          "floor": 2,
          "x": 1031,
          "y": 310
        },
        "n2-r-s1": {
          "id": "n2-r-s1",
          "floor": 2,
          "x": 1031,
          "y": 610
        },
        "n2-r-s2": {
          "id": "n2-r-s2",
          "floor": 2,
          "x": 1031,
          "y": 685,
          "stairLabel": "южная лестница правого крыла"
        },
        "n2-r-pass": {
          "id": "n2-r-pass",
          "floor": 2,
          "x": 955,
          "y": 290
        },
        "n3-l-top": {
          "id": "n3-l-top",
          "floor": 3,
          "x": 133,
          "y": 270,
          "stairLabel": "лестница в конце левого крыла"
        },
        "n3-l-mid": {
          "id": "n3-l-mid",
          "floor": 3,
          "x": 133,
          "y": 355
        },
        "n3-l-stairs": {
          "id": "n3-l-stairs",
          "floor": 3,
          "x": 133,
          "y": 440,
          "stairLabel": "левая лестница"
        },
        "n3-l-junc": {
          "id": "n3-l-junc",
          "floor": 3,
          "x": 133,
          "y": 531
        },
        "n3-c1": {
          "id": "n3-c1",
          "floor": 3,
          "x": 260,
          "y": 531
        },
        "n3-c2": {
          "id": "n3-c2",
          "floor": 3,
          "x": 340,
          "y": 531
        },
        "n3-c3": {
          "id": "n3-c3",
          "floor": 3,
          "x": 420,
          "y": 531
        },
        "n3-c4": {
          "id": "n3-c4",
          "floor": 3,
          "x": 500,
          "y": 531
        },
        "n3-c-stairs-w": {
          "id": "n3-c-stairs-w",
          "floor": 3,
          "x": 556,
          "y": 531,
          "stairLabel": "лестница в центре коридора"
        },
        "n3-c-lobby": {
          "id": "n3-c-lobby",
          "floor": 3,
          "x": 623,
          "y": 531,
          "stairLabel": "главная лестница"
        },
        "n3-c5": {
          "id": "n3-c5",
          "floor": 3,
          "x": 710,
          "y": 531
        },
        "n3-c6": {
          "id": "n3-c6",
          "floor": 3,
          "x": 800,
          "y": 531
        },
        "n3-c7": {
          "id": "n3-c7",
          "floor": 3,
          "x": 890,
          "y": 531
        },
        "n3-r-stairs": {
          "id": "n3-r-stairs",
          "floor": 3,
          "x": 988,
          "y": 531,
          "stairLabel": "правая лестница"
        },
        "n3-r-junc": {
          "id": "n3-r-junc",
          "floor": 3,
          "x": 1031,
          "y": 531
        },
        "n3-n-stairs-s": {
          "id": "n3-n-stairs-s",
          "floor": 3,
          "x": 623,
          "y": 446,
          "stairLabel": "главная лестница"
        },
        "n3-n-gym": {
          "id": "n3-n-gym",
          "floor": 3,
          "x": 623,
          "y": 395
        },
        "n3-n-stairs-m": {
          "id": "n3-n-stairs-m",
          "floor": 3,
          "x": 623,
          "y": 232,
          "stairLabel": "лестница у столовой"
        },
        "n3-n-mid": {
          "id": "n3-n-mid",
          "floor": 3,
          "x": 623,
          "y": 150
        },
        "n3-n-top": {
          "id": "n3-n-top",
          "floor": 3,
          "x": 623,
          "y": 64,
          "stairLabel": "дальняя северная лестница"
        },
        "n3-r-n1": {
          "id": "n3-r-n1",
          "floor": 3,
          "x": 1031,
          "y": 410
        },
        "n3-r-n2": {
          "id": "n3-r-n2",
          "floor": 3,
          "x": 1031,
          "y": 310
        },
        "n3-r-s1": {
          "id": "n3-r-s1",
          "floor": 3,
          "x": 1031,
          "y": 610
        },
        "n3-r-s2": {
          "id": "n3-r-s2",
          "floor": 3,
          "x": 1031,
          "y": 685,
          "stairLabel": "южная лестница правого крыла"
        },
        "n4-l-top": {
          "id": "n4-l-top",
          "floor": 4,
          "x": 133,
          "y": 270,
          "stairLabel": "лестница в конце левого крыла"
        },
        "n4-l-mid": {
          "id": "n4-l-mid",
          "floor": 4,
          "x": 133,
          "y": 355
        },
        "n4-l-stairs": {
          "id": "n4-l-stairs",
          "floor": 4,
          "x": 133,
          "y": 440,
          "stairLabel": "левая лестница"
        },
        "n4-l-junc": {
          "id": "n4-l-junc",
          "floor": 4,
          "x": 133,
          "y": 531
        },
        "n4-c1": {
          "id": "n4-c1",
          "floor": 4,
          "x": 260,
          "y": 531
        },
        "n4-c2": {
          "id": "n4-c2",
          "floor": 4,
          "x": 340,
          "y": 531
        },
        "n4-c3": {
          "id": "n4-c3",
          "floor": 4,
          "x": 420,
          "y": 531
        },
        "n4-c4": {
          "id": "n4-c4",
          "floor": 4,
          "x": 500,
          "y": 531
        },
        "n4-c-stairs-w": {
          "id": "n4-c-stairs-w",
          "floor": 4,
          "x": 556,
          "y": 531,
          "stairLabel": "лестница в центре коридора"
        },
        "n4-c-lobby": {
          "id": "n4-c-lobby",
          "floor": 4,
          "x": 623,
          "y": 531,
          "stairLabel": "главная лестница"
        },
        "n4-c5": {
          "id": "n4-c5",
          "floor": 4,
          "x": 710,
          "y": 531
        },
        "n4-c6": {
          "id": "n4-c6",
          "floor": 4,
          "x": 800,
          "y": 531
        },
        "n4-c7": {
          "id": "n4-c7",
          "floor": 4,
          "x": 890,
          "y": 531
        },
        "n4-r-stairs": {
          "id": "n4-r-stairs",
          "floor": 4,
          "x": 988,
          "y": 531,
          "stairLabel": "правая лестница"
        },
        "n4-r-junc": {
          "id": "n4-r-junc",
          "floor": 4,
          "x": 1031,
          "y": 531
        },
        "n4-n-stairs-s": {
          "id": "n4-n-stairs-s",
          "floor": 4,
          "x": 623,
          "y": 446,
          "stairLabel": "главная лестница"
        },
        "n4-n-fiz": {
          "id": "n4-n-fiz",
          "floor": 4,
          "x": 623,
          "y": 412
        },
        "n4-n-stairs-m": {
          "id": "n4-n-stairs-m",
          "floor": 4,
          "x": 623,
          "y": 232,
          "stairLabel": "лестница у столовой"
        },
        "n4-n-mid": {
          "id": "n4-n-mid",
          "floor": 4,
          "x": 623,
          "y": 150
        },
        "n4-n-top": {
          "id": "n4-n-top",
          "floor": 4,
          "x": 623,
          "y": 64,
          "stairLabel": "дальняя северная лестница"
        },
        "n5-n-stairs-m": {
          "id": "n5-n-stairs-m",
          "floor": 5,
          "x": 623,
          "y": 232,
          "stairLabel": "лестница у столовой"
        },
        "n5-n-mid": {
          "id": "n5-n-mid",
          "floor": 5,
          "x": 623,
          "y": 150
        },
        "n5-n-top": {
          "id": "n5-n-top",
          "floor": 5,
          "x": 623,
          "y": 64,
          "stairLabel": "дальняя северная лестница"
        }
      },
      "edges": [
        [
          "n1-l-top",
          "n1-l-mid"
        ],
        [
          "n1-l-mid",
          "n1-l-stairs"
        ],
        [
          "n1-l-stairs",
          "n1-l-junc"
        ],
        [
          "n1-l-junc",
          "n1-l-hall"
        ],
        [
          "n1-l-junc",
          "n1-c1"
        ],
        [
          "n1-c1",
          "n1-c2"
        ],
        [
          "n1-c2",
          "n1-c3"
        ],
        [
          "n1-c3",
          "n1-c4"
        ],
        [
          "n1-c4",
          "n1-c-stairs-w"
        ],
        [
          "n1-c-stairs-w",
          "n1-c-lobby"
        ],
        [
          "n1-r-stairs",
          "n1-r-n1"
        ],
        [
          "n1-r-n1",
          "n1-r-n2"
        ],
        [
          "n1-c-lobby",
          "n1-n-stairs-s"
        ],
        [
          "n1-n-stairs-s",
          "n1-n-1"
        ],
        [
          "n1-n-1",
          "n1-n-2"
        ],
        [
          "n1-n-2",
          "n1-n-3"
        ],
        [
          "n2-l-top",
          "n2-l-mid"
        ],
        [
          "n2-l-mid",
          "n2-l-stairs"
        ],
        [
          "n2-l-stairs",
          "n2-l-junc"
        ],
        [
          "n2-l-junc",
          "n2-l-hall"
        ],
        [
          "n2-l-junc",
          "n2-c1"
        ],
        [
          "n2-c1",
          "n2-c2"
        ],
        [
          "n2-c2",
          "n2-c3"
        ],
        [
          "n2-c3",
          "n2-c4"
        ],
        [
          "n2-c4",
          "n2-c-stairs-w"
        ],
        [
          "n2-c-stairs-w",
          "n2-c-lobby"
        ],
        [
          "n2-c-lobby",
          "n2-c5"
        ],
        [
          "n2-c5",
          "n2-c6"
        ],
        [
          "n2-c6",
          "n2-c7"
        ],
        [
          "n2-c7",
          "n2-r-stairs"
        ],
        [
          "n2-r-stairs",
          "n2-r-junc"
        ],
        [
          "n2-c-lobby",
          "n2-n-stairs-s"
        ],
        [
          "n2-n-stairs-s",
          "n2-n-1"
        ],
        [
          "n2-n-1",
          "n2-n-2"
        ],
        [
          "n2-n-2",
          "n2-n-stairs-m"
        ],
        [
          "n2-n-stairs-m",
          "n2-n-3"
        ],
        [
          "n2-r-junc",
          "n2-r-n1"
        ],
        [
          "n2-r-n1",
          "n2-r-n2"
        ],
        [
          "n2-r-junc",
          "n2-r-s1"
        ],
        [
          "n2-r-s1",
          "n2-r-s2"
        ],
        [
          "n2-r-n2",
          "n2-r-pass"
        ],
        [
          "n3-l-top",
          "n3-l-mid"
        ],
        [
          "n3-l-mid",
          "n3-l-stairs"
        ],
        [
          "n3-l-stairs",
          "n3-l-junc"
        ],
        [
          "n3-l-junc",
          "n3-c1"
        ],
        [
          "n3-c1",
          "n3-c2"
        ],
        [
          "n3-c2",
          "n3-c3"
        ],
        [
          "n3-c3",
          "n3-c4"
        ],
        [
          "n3-c4",
          "n3-c-stairs-w"
        ],
        [
          "n3-c-stairs-w",
          "n3-c-lobby"
        ],
        [
          "n3-c-lobby",
          "n3-c5"
        ],
        [
          "n3-c5",
          "n3-c6"
        ],
        [
          "n3-c6",
          "n3-c7"
        ],
        [
          "n3-c7",
          "n3-r-stairs"
        ],
        [
          "n3-r-stairs",
          "n3-r-junc"
        ],
        [
          "n3-c-lobby",
          "n3-n-stairs-s"
        ],
        [
          "n3-n-stairs-s",
          "n3-n-gym"
        ],
        [
          "n3-n-stairs-m",
          "n3-n-mid"
        ],
        [
          "n3-n-mid",
          "n3-n-top"
        ],
        [
          "n3-r-junc",
          "n3-r-n1"
        ],
        [
          "n3-r-n1",
          "n3-r-n2"
        ],
        [
          "n3-r-junc",
          "n3-r-s1"
        ],
        [
          "n3-r-s1",
          "n3-r-s2"
        ],
        [
          "n4-l-top",
          "n4-l-mid"
        ],
        [
          "n4-l-mid",
          "n4-l-stairs"
        ],
        [
          "n4-l-stairs",
          "n4-l-junc"
        ],
        [
          "n4-l-junc",
          "n4-c1"
        ],
        [
          "n4-c1",
          "n4-c2"
        ],
        [
          "n4-c2",
          "n4-c3"
        ],
        [
          "n4-c3",
          "n4-c4"
        ],
        [
          "n4-c4",
          "n4-c-stairs-w"
        ],
        [
          "n4-c-stairs-w",
          "n4-c-lobby"
        ],
        [
          "n4-c-lobby",
          "n4-c5"
        ],
        [
          "n4-c5",
          "n4-c6"
        ],
        [
          "n4-c6",
          "n4-c7"
        ],
        [
          "n4-c7",
          "n4-r-stairs"
        ],
        [
          "n4-r-stairs",
          "n4-r-junc"
        ],
        [
          "n4-c-lobby",
          "n4-n-stairs-s"
        ],
        [
          "n4-n-stairs-s",
          "n4-n-fiz"
        ],
        [
          "n4-n-stairs-m",
          "n4-n-mid"
        ],
        [
          "n4-n-mid",
          "n4-n-top"
        ],
        [
          "n5-n-stairs-m",
          "n5-n-mid"
        ],
        [
          "n5-n-mid",
          "n5-n-top"
        ],
        [
          "n1-l-stairs",
          "n2-l-stairs",
          95
        ],
        [
          "n1-l-top",
          "n2-l-top",
          120
        ],
        [
          "n1-c-stairs-w",
          "n2-c-stairs-w",
          95
        ],
        [
          "n1-n-stairs-s",
          "n2-n-stairs-s",
          85
        ],
        [
          "n1-r-stairs",
          "n2-r-stairs",
          95
        ],
        [
          "n2-l-stairs",
          "n3-l-stairs",
          95
        ],
        [
          "n2-l-top",
          "n3-l-top",
          120
        ],
        [
          "n2-c-stairs-w",
          "n3-c-stairs-w",
          95
        ],
        [
          "n2-n-stairs-s",
          "n3-n-stairs-s",
          85
        ],
        [
          "n2-r-stairs",
          "n3-r-stairs",
          95
        ],
        [
          "n3-l-stairs",
          "n4-l-stairs",
          95
        ],
        [
          "n3-l-top",
          "n4-l-top",
          120
        ],
        [
          "n3-c-stairs-w",
          "n4-c-stairs-w",
          95
        ],
        [
          "n3-n-stairs-s",
          "n4-n-stairs-s",
          85
        ],
        [
          "n3-r-stairs",
          "n4-r-stairs",
          95
        ],
        [
          "n2-r-s2",
          "n3-r-s2",
          110
        ],
        [
          "n2-n-stairs-m",
          "n3-n-stairs-m",
          85
        ],
        [
          "n3-n-stairs-m",
          "n4-n-stairs-m",
          85
        ],
        [
          "n4-n-stairs-m",
          "n5-n-stairs-m",
          85
        ],
        [
          "n3-n-top",
          "n4-n-top",
          95
        ],
        [
          "n4-n-top",
          "n5-n-top",
          95
        ]
      ]
    }
  },
  "uk1": {
    "id": "uk1",
    "code": "УК-1",
    "name": "Учебный корпус №1",
    "address": "ул. Анохина, 20",
    "worldW": 1200,
    "worldH": 760,
    "metersPerUnit": 0.08,
    "availableFloors": [
      4,
      3,
      2,
      1
    ],
    "defaultFloor": 1,
    "defaultStartId": "uk1-1-entrance",
    "defaultEndId": "uk1-2-208",
    "floors": {
      "1": {
        "id": 1,
        "shortLabel": "1",
        "label": "1 этаж",
        "subtitle": "Вход (ул. Анохина, 20), Центр карьеры (109, 113), Профком студентов (110–111), Отдел соц. работы (116), РСО (104)",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 108,
            "y": 224,
            "w": 984,
            "h": 302
          }
        ],
        "footprintPaths": [
          "M 108 224 H 1092 V 526 H 108 Z"
        ],
        "corridors": [
          {
            "x": 116,
            "y": 354,
            "w": 968,
            "h": 42
          }
        ],
        "wingLabels": [
          {
            "x": 600,
            "y": 204,
            "text": "Фасад · ул. Анохина, 20"
          },
          {
            "x": 200,
            "y": 552,
            "text": "Западное крыло (Л1)"
          },
          {
            "x": 990,
            "y": 552,
            "text": "Восточное крыло (Л2)"
          }
        ],
        "places": [
          {
            "id": "uk1-1-103",
            "floor": 1,
            "code": "103",
            "name": "КПУ",
            "category": "admin",
            "x": 116,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u1-l-end",
            "description": "Кабинет 103 (КПУ).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-104",
            "floor": 1,
            "code": "104",
            "name": "РСО",
            "category": "hall",
            "x": 194,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u1-l-end",
            "description": "Штаб Российских студенческих отрядов (РСО).",
            "aliases": [
              "рсо",
              "отряды"
            ],
            "popular": true
          },
          {
            "id": "uk1-1-102",
            "floor": 1,
            "code": "102",
            "name": "ПТО",
            "category": "admin",
            "x": 116,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u1-l-end",
            "description": "Кабинет 102 (ПТО).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-101",
            "floor": 1,
            "code": "101",
            "name": "ПТО",
            "category": "admin",
            "x": 194,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u1-l-end",
            "description": "Кабинет 101 (ПТО).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-l-stairs",
            "floor": 1,
            "code": "Л1",
            "name": "Лестница Л1 и вход",
            "category": "stairs",
            "x": 272,
            "y": 404,
            "w": 62,
            "h": 114,
            "doorNode": "u1-l-stairs",
            "description": "Западная лестница и выход из корпуса.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-entrance",
            "floor": 1,
            "code": "ВХОД",
            "name": "Вход (ул. Анохина, 20)",
            "category": "exit",
            "x": 272,
            "y": 232,
            "w": 62,
            "h": 114,
            "doorNode": "u1-l-stairs",
            "description": "Главный вход и вахта Учебного корпуса №1 (ул. Анохина, 20).",
            "aliases": [
              "вход",
              "вахта",
              "главный вход"
            ],
            "popular": true
          },
          {
            "id": "uk1-1-wc-n",
            "floor": 1,
            "code": "WC",
            "name": "Туалет (1 этаж)",
            "category": "wc",
            "x": 342,
            "y": 232,
            "w": 68,
            "h": 114,
            "doorNode": "u1-c1",
            "description": "Туалет на 1 этаже у входа.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "uk1-1-109",
            "floor": 1,
            "code": "109",
            "name": "Центр карьеры",
            "category": "admin",
            "x": 542,
            "y": 232,
            "w": 108,
            "h": 114,
            "doorNode": "u1-c2",
            "description": "Центр карьеры ПетрГУ (каб. 109).",
            "aliases": [
              "карьера",
              "работа",
              "стажировка"
            ],
            "popular": true
          },
          {
            "id": "uk1-1-110",
            "floor": 1,
            "code": "110–111",
            "name": "Профком студентов",
            "category": "admin",
            "x": 654,
            "y": 232,
            "w": 152,
            "h": 114,
            "doorNode": "u1-c3",
            "description": "Профком студентов ПетрГУ (каб. 110–111).",
            "aliases": [
              "110",
              "111",
              "профком",
              "профсоюз"
            ],
            "popular": true
          },
          {
            "id": "uk1-1-112",
            "floor": 1,
            "code": "112",
            "name": "Кабинет 112",
            "category": "admin",
            "x": 810,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u1-r-stairs",
            "description": "Кабинет 112.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-113",
            "floor": 1,
            "code": "113",
            "name": "Центр карьеры",
            "category": "admin",
            "x": 464,
            "y": 404,
            "w": 110,
            "h": 114,
            "doorNode": "u1-c1",
            "description": "Центр карьеры ПетрГУ (каб. 113).",
            "aliases": [
              "карьера"
            ],
            "popular": true
          },
          {
            "id": "uk1-1-114",
            "floor": 1,
            "code": "114",
            "name": "Кабинет 114",
            "category": "admin",
            "x": 614,
            "y": 404,
            "w": 54,
            "h": 114,
            "doorNode": "u1-c2",
            "description": "Кабинет 114.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-115",
            "floor": 1,
            "code": "115",
            "name": "Кабинет 115",
            "category": "admin",
            "x": 672,
            "y": 404,
            "w": 72,
            "h": 114,
            "doorNode": "u1-c3",
            "description": "Кабинет 115.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-116",
            "floor": 1,
            "code": "116",
            "name": "Отдел соц. работы",
            "category": "admin",
            "x": 748,
            "y": 404,
            "w": 116,
            "h": 114,
            "doorNode": "u1-c3",
            "description": "Отдел социальной работы ПетрГУ.",
            "aliases": [
              "социальная работа",
              "матпомощь",
              "стипендия"
            ],
            "popular": true
          },
          {
            "id": "uk1-1-r-stairs",
            "floor": 1,
            "code": "Л2",
            "name": "Лестница Л2",
            "category": "stairs",
            "x": 870,
            "y": 404,
            "w": 66,
            "h": 114,
            "doorNode": "u1-r-stairs",
            "description": "Восточная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-wc-s",
            "floor": 1,
            "code": "WC",
            "name": "Туалет (восток)",
            "category": "wc",
            "x": 940,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u1-r-end",
            "description": "Туалет в восточном крыле 1 этажа.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": false
          },
          {
            "id": "uk1-1-100",
            "floor": 1,
            "code": "100",
            "name": "Кабинет 100",
            "category": "room",
            "x": 1018,
            "y": 232,
            "w": 66,
            "h": 114,
            "doorNode": "u1-r-end",
            "description": "Кабинет 100.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-98",
            "floor": 1,
            "code": "98",
            "name": "Кабинет 98",
            "category": "room",
            "x": 940,
            "y": 404,
            "w": 70,
            "h": 114,
            "doorNode": "u1-r-end",
            "description": "Кабинет 98.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-1-99",
            "floor": 1,
            "code": "99",
            "name": "Кабинет 99",
            "category": "room",
            "x": 1014,
            "y": 404,
            "w": 70,
            "h": 114,
            "doorNode": "u1-r-end",
            "description": "Кабинет 99.",
            "aliases": [],
            "popular": false
          }
        ]
      },
      "2": {
        "id": 2,
        "shortLabel": "2",
        "label": "2 этаж",
        "subtitle": "Учебные аудитории 201–214 и санузел",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 108,
            "y": 224,
            "w": 984,
            "h": 302
          }
        ],
        "footprintPaths": [
          "M 108 224 H 1092 V 526 H 108 Z"
        ],
        "corridors": [
          {
            "x": 116,
            "y": 354,
            "w": 968,
            "h": 42
          }
        ],
        "wingLabels": [
          {
            "x": 600,
            "y": 204,
            "text": "Фасад · ул. Анохина, 20"
          },
          {
            "x": 200,
            "y": 552,
            "text": "Западное крыло (Л1)"
          },
          {
            "x": 990,
            "y": 552,
            "text": "Восточное крыло (Л2)"
          }
        ],
        "places": [
          {
            "id": "uk1-2-203",
            "floor": 2,
            "code": "203",
            "name": "Аудитория 203",
            "category": "room",
            "x": 116,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u2-l-end",
            "description": "Учебная аудитория 203 (ул. Анохина, 20).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-204",
            "floor": 2,
            "code": "204",
            "name": "Аудитория 204",
            "category": "room",
            "x": 194,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u2-l-end",
            "description": "Учебная аудитория 204.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-202",
            "floor": 2,
            "code": "202",
            "name": "Аудитория 202",
            "category": "room",
            "x": 116,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u2-l-end",
            "description": "Учебная аудитория 202.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-201",
            "floor": 2,
            "code": "201",
            "name": "Аудитория 201",
            "category": "room",
            "x": 194,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u2-l-end",
            "description": "Учебная аудитория 201.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-l-stairs",
            "floor": 2,
            "code": "Л1",
            "name": "Лестница Л1",
            "category": "stairs",
            "x": 272,
            "y": 404,
            "w": 62,
            "h": 114,
            "doorNode": "u2-l-stairs",
            "description": "Западная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-206",
            "floor": 2,
            "code": "206",
            "name": "Аудитория 206",
            "category": "room",
            "x": 342,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u2-c1",
            "description": "Большая учебная аудитория 206 (34 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-2-208",
            "floor": 2,
            "code": "208",
            "name": "Аудитория 208",
            "category": "room",
            "x": 520,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u2-c2",
            "description": "Большая учебная аудитория 208 (34 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-2-210",
            "floor": 2,
            "code": "210",
            "name": "Аудитория 210",
            "category": "room",
            "x": 698,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u2-c3",
            "description": "Большая учебная аудитория 210 (34 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-2-205",
            "floor": 2,
            "code": "205",
            "name": "Аудитория 205",
            "category": "room",
            "x": 342,
            "y": 404,
            "w": 112,
            "h": 114,
            "doorNode": "u2-c1",
            "description": "Учебная аудитория 205.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-207",
            "floor": 2,
            "code": "207",
            "name": "Аудитория 207",
            "category": "room",
            "x": 458,
            "y": 404,
            "w": 166,
            "h": 114,
            "doorNode": "u2-c2",
            "description": "Большая учебная аудитория 207 (35 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-2-209",
            "floor": 2,
            "code": "209",
            "name": "Аудитория 209",
            "category": "room",
            "x": 628,
            "y": 404,
            "w": 106,
            "h": 114,
            "doorNode": "u2-c2",
            "description": "Учебная аудитория 209.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-211",
            "floor": 2,
            "code": "211",
            "name": "Аудитория 211",
            "category": "room",
            "x": 738,
            "y": 404,
            "w": 126,
            "h": 114,
            "doorNode": "u2-c3",
            "description": "Учебная аудитория 211.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-r-stairs",
            "floor": 2,
            "code": "Л2",
            "name": "Лестница Л2",
            "category": "stairs",
            "x": 870,
            "y": 404,
            "w": 66,
            "h": 114,
            "doorNode": "u2-r-stairs",
            "description": "Восточная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-wc",
            "floor": 2,
            "code": "WC",
            "name": "Туалет (2 этаж)",
            "category": "wc",
            "x": 940,
            "y": 232,
            "w": 68,
            "h": 114,
            "doorNode": "u2-r-end",
            "description": "Туалет на 2 этаже.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "uk1-2-212",
            "floor": 2,
            "code": "212",
            "name": "Аудитория 212",
            "category": "room",
            "x": 1012,
            "y": 232,
            "w": 72,
            "h": 114,
            "doorNode": "u2-r-end",
            "description": "Учебная аудитория 212.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-214",
            "floor": 2,
            "code": "214",
            "name": "Аудитория 214",
            "category": "room",
            "x": 940,
            "y": 404,
            "w": 70,
            "h": 114,
            "doorNode": "u2-r-end",
            "description": "Учебная аудитория 214.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-2-213",
            "floor": 2,
            "code": "213",
            "name": "Аудитория 213",
            "category": "room",
            "x": 1014,
            "y": 404,
            "w": 70,
            "h": 114,
            "doorNode": "u2-r-end",
            "description": "Учебная аудитория 213.",
            "aliases": [],
            "popular": false
          }
        ]
      },
      "3": {
        "id": 3,
        "shortLabel": "3",
        "label": "3 этаж",
        "subtitle": "Учебные аудитории 301–314 и санузел",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 108,
            "y": 224,
            "w": 984,
            "h": 302
          }
        ],
        "footprintPaths": [
          "M 108 224 H 1092 V 526 H 108 Z"
        ],
        "corridors": [
          {
            "x": 116,
            "y": 354,
            "w": 968,
            "h": 42
          }
        ],
        "wingLabels": [
          {
            "x": 600,
            "y": 204,
            "text": "Фасад · ул. Анохина, 20"
          },
          {
            "x": 200,
            "y": 552,
            "text": "Западное крыло (Л1)"
          },
          {
            "x": 990,
            "y": 552,
            "text": "Восточное крыло (Л2)"
          }
        ],
        "places": [
          {
            "id": "uk1-3-303",
            "floor": 3,
            "code": "303",
            "name": "Аудитория 303",
            "category": "room",
            "x": 116,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u3-l-end",
            "description": "Учебная аудитория 303 (ул. Анохина, 20).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-304",
            "floor": 3,
            "code": "304",
            "name": "Аудитория 304",
            "category": "room",
            "x": 194,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u3-l-end",
            "description": "Учебная аудитория 304.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-302",
            "floor": 3,
            "code": "302",
            "name": "Аудитория 302",
            "category": "room",
            "x": 116,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u3-l-end",
            "description": "Учебная аудитория 302 (рядом 302а).",
            "aliases": [
              "302а"
            ],
            "popular": false
          },
          {
            "id": "uk1-3-301",
            "floor": 3,
            "code": "301",
            "name": "Аудитория 301",
            "category": "room",
            "x": 194,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u3-l-end",
            "description": "Учебная аудитория 301.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-l-stairs",
            "floor": 3,
            "code": "Л1",
            "name": "Лестница Л1",
            "category": "stairs",
            "x": 272,
            "y": 404,
            "w": 62,
            "h": 114,
            "doorNode": "u3-l-stairs",
            "description": "Западная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-306",
            "floor": 3,
            "code": "306",
            "name": "Аудитория 306",
            "category": "room",
            "x": 342,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u3-c1",
            "description": "Большая учебная аудитория 306 (34 м²). Рядом 306а.",
            "aliases": [
              "306а"
            ],
            "popular": true
          },
          {
            "id": "uk1-3-308",
            "floor": 3,
            "code": "308",
            "name": "Аудитория 308",
            "category": "room",
            "x": 520,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u3-c2",
            "description": "Большая учебная аудитория 308 (34 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-3-310",
            "floor": 3,
            "code": "310",
            "name": "Аудитория 310",
            "category": "room",
            "x": 698,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u3-c3",
            "description": "Большая учебная аудитория 310 (34 м²). Рядом 310а.",
            "aliases": [
              "310а"
            ],
            "popular": true
          },
          {
            "id": "uk1-3-305",
            "floor": 3,
            "code": "305",
            "name": "Аудитория 305",
            "category": "room",
            "x": 342,
            "y": 404,
            "w": 112,
            "h": 114,
            "doorNode": "u3-c1",
            "description": "Учебная аудитория 305.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-307",
            "floor": 3,
            "code": "307",
            "name": "Аудитория 307",
            "category": "room",
            "x": 458,
            "y": 404,
            "w": 166,
            "h": 114,
            "doorNode": "u3-c2",
            "description": "Большая учебная аудитория 307 (35 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-3-309",
            "floor": 3,
            "code": "309",
            "name": "Аудитория 309",
            "category": "room",
            "x": 628,
            "y": 404,
            "w": 106,
            "h": 114,
            "doorNode": "u3-c2",
            "description": "Учебная аудитория 309.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-311",
            "floor": 3,
            "code": "311",
            "name": "Аудитория 311",
            "category": "room",
            "x": 738,
            "y": 404,
            "w": 126,
            "h": 114,
            "doorNode": "u3-c3",
            "description": "Учебная аудитория 311.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-r-stairs",
            "floor": 3,
            "code": "Л2",
            "name": "Лестница Л2",
            "category": "stairs",
            "x": 870,
            "y": 404,
            "w": 66,
            "h": 114,
            "doorNode": "u3-r-stairs",
            "description": "Восточная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-wc",
            "floor": 3,
            "code": "WC",
            "name": "Туалет (3 этаж)",
            "category": "wc",
            "x": 940,
            "y": 232,
            "w": 68,
            "h": 114,
            "doorNode": "u3-r-end",
            "description": "Туалет на 3 этаже.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "uk1-3-312",
            "floor": 3,
            "code": "312",
            "name": "Аудитория 312",
            "category": "room",
            "x": 1012,
            "y": 232,
            "w": 72,
            "h": 114,
            "doorNode": "u3-r-end",
            "description": "Учебная аудитория 312.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-314",
            "floor": 3,
            "code": "314",
            "name": "Аудитория 314",
            "category": "room",
            "x": 940,
            "y": 404,
            "w": 70,
            "h": 114,
            "doorNode": "u3-r-end",
            "description": "Учебная аудитория 314.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-3-313",
            "floor": 3,
            "code": "313",
            "name": "Аудитория 313",
            "category": "room",
            "x": 1014,
            "y": 404,
            "w": 70,
            "h": 114,
            "doorNode": "u3-r-end",
            "description": "Учебная аудитория 313.",
            "aliases": [],
            "popular": false
          }
        ]
      },
      "4": {
        "id": 4,
        "shortLabel": "4",
        "label": "4 этаж",
        "subtitle": "Учебные аудитории 401–412 и санузел",
        "viewBox": "0 0 1200 760",
        "footprintRects": [
          {
            "x": 108,
            "y": 224,
            "w": 984,
            "h": 302
          }
        ],
        "footprintPaths": [
          "M 108 224 H 1092 V 526 H 108 Z"
        ],
        "corridors": [
          {
            "x": 116,
            "y": 354,
            "w": 968,
            "h": 42
          }
        ],
        "wingLabels": [
          {
            "x": 600,
            "y": 204,
            "text": "Фасад · ул. Анохина, 20"
          },
          {
            "x": 200,
            "y": 552,
            "text": "Западное крыло (Л1)"
          },
          {
            "x": 990,
            "y": 552,
            "text": "Восточное крыло (Л2)"
          }
        ],
        "places": [
          {
            "id": "uk1-4-403",
            "floor": 4,
            "code": "403",
            "name": "Аудитория 403",
            "category": "room",
            "x": 116,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u4-l-end",
            "description": "Учебная аудитория 403 (ул. Анохина, 20).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-404",
            "floor": 4,
            "code": "404",
            "name": "Аудитория 404",
            "category": "room",
            "x": 194,
            "y": 232,
            "w": 74,
            "h": 114,
            "doorNode": "u4-l-end",
            "description": "Учебная аудитория 404.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-402",
            "floor": 4,
            "code": "402",
            "name": "Аудитория 402",
            "category": "room",
            "x": 116,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u4-l-end",
            "description": "Учебная аудитория 402 (рядом 402а).",
            "aliases": [
              "402а"
            ],
            "popular": false
          },
          {
            "id": "uk1-4-401",
            "floor": 4,
            "code": "401",
            "name": "Аудитория 401",
            "category": "room",
            "x": 194,
            "y": 404,
            "w": 74,
            "h": 114,
            "doorNode": "u4-l-end",
            "description": "Учебная аудитория 401.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-l-stairs",
            "floor": 4,
            "code": "Л1",
            "name": "Лестница Л1",
            "category": "stairs",
            "x": 272,
            "y": 404,
            "w": 62,
            "h": 114,
            "doorNode": "u4-l-stairs",
            "description": "Западная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-406",
            "floor": 4,
            "code": "406",
            "name": "Аудитория 406",
            "category": "room",
            "x": 342,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u4-c1",
            "description": "Большая учебная аудитория 406 (34 м²). Рядом 406а.",
            "aliases": [
              "406а"
            ],
            "popular": true
          },
          {
            "id": "uk1-4-408",
            "floor": 4,
            "code": "408",
            "name": "Аудитория 408",
            "category": "room",
            "x": 520,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u4-c2",
            "description": "Большая учебная аудитория 408 (34 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-4-410",
            "floor": 4,
            "code": "410",
            "name": "Аудитория 410",
            "category": "room",
            "x": 698,
            "y": 232,
            "w": 174,
            "h": 114,
            "doorNode": "u4-c3",
            "description": "Большая учебная аудитория 410 (34 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-4-405",
            "floor": 4,
            "code": "405",
            "name": "Аудитория 405",
            "category": "room",
            "x": 342,
            "y": 404,
            "w": 112,
            "h": 114,
            "doorNode": "u4-c1",
            "description": "Учебная аудитория 405.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-407",
            "floor": 4,
            "code": "407",
            "name": "Аудитория 407",
            "category": "room",
            "x": 458,
            "y": 404,
            "w": 166,
            "h": 114,
            "doorNode": "u4-c2",
            "description": "Большая учебная аудитория 407 (35 м²).",
            "aliases": [],
            "popular": true
          },
          {
            "id": "uk1-4-409",
            "floor": 4,
            "code": "409",
            "name": "Аудитория 409",
            "category": "room",
            "x": 628,
            "y": 404,
            "w": 106,
            "h": 114,
            "doorNode": "u4-c2",
            "description": "Учебная аудитория 409.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-411",
            "floor": 4,
            "code": "411",
            "name": "Аудитория 411",
            "category": "room",
            "x": 738,
            "y": 404,
            "w": 126,
            "h": 114,
            "doorNode": "u4-c3",
            "description": "Учебная аудитория 411.",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-r-stairs",
            "floor": 4,
            "code": "Л2",
            "name": "Лестница Л2",
            "category": "stairs",
            "x": 870,
            "y": 404,
            "w": 66,
            "h": 114,
            "doorNode": "u4-r-stairs",
            "description": "Восточная лестница (1–4 этажи).",
            "aliases": [],
            "popular": false
          },
          {
            "id": "uk1-4-wc",
            "floor": 4,
            "code": "WC",
            "name": "Туалет (4 этаж)",
            "category": "wc",
            "x": 940,
            "y": 232,
            "w": 68,
            "h": 114,
            "doorNode": "u4-r-end",
            "description": "Туалет на 4 этаже.",
            "aliases": [
              "туалет",
              "wc"
            ],
            "popular": true
          },
          {
            "id": "uk1-4-412",
            "floor": 4,
            "code": "412",
            "name": "Аудитория 412",
            "category": "room",
            "x": 1012,
            "y": 232,
            "w": 72,
            "h": 114,
            "doorNode": "u4-r-end",
            "description": "Учебная аудитория 412.",
            "aliases": [],
            "popular": false
          }
        ]
      }
    },
    "graph": {
      "nodes": {
        "u1-l-end": {
          "id": "u1-l-end",
          "floor": 1,
          "x": 165,
          "y": 376
        },
        "u1-l-stairs": {
          "id": "u1-l-stairs",
          "floor": 1,
          "x": 290,
          "y": 376,
          "stairLabel": "западная лестница у входа"
        },
        "u1-c1": {
          "id": "u1-c1",
          "floor": 1,
          "x": 430,
          "y": 376
        },
        "u1-c2": {
          "id": "u1-c2",
          "floor": 1,
          "x": 595,
          "y": 376
        },
        "u1-c3": {
          "id": "u1-c3",
          "floor": 1,
          "x": 760,
          "y": 376
        },
        "u1-r-stairs": {
          "id": "u1-r-stairs",
          "floor": 1,
          "x": 905,
          "y": 376,
          "stairLabel": "восточная лестница"
        },
        "u1-r-end": {
          "id": "u1-r-end",
          "floor": 1,
          "x": 1025,
          "y": 376
        },
        "u2-l-end": {
          "id": "u2-l-end",
          "floor": 2,
          "x": 165,
          "y": 376
        },
        "u2-l-stairs": {
          "id": "u2-l-stairs",
          "floor": 2,
          "x": 290,
          "y": 376,
          "stairLabel": "западная лестница у входа"
        },
        "u2-c1": {
          "id": "u2-c1",
          "floor": 2,
          "x": 430,
          "y": 376
        },
        "u2-c2": {
          "id": "u2-c2",
          "floor": 2,
          "x": 595,
          "y": 376
        },
        "u2-c3": {
          "id": "u2-c3",
          "floor": 2,
          "x": 760,
          "y": 376
        },
        "u2-r-stairs": {
          "id": "u2-r-stairs",
          "floor": 2,
          "x": 905,
          "y": 376,
          "stairLabel": "восточная лестница"
        },
        "u2-r-end": {
          "id": "u2-r-end",
          "floor": 2,
          "x": 1025,
          "y": 376
        },
        "u3-l-end": {
          "id": "u3-l-end",
          "floor": 3,
          "x": 165,
          "y": 376
        },
        "u3-l-stairs": {
          "id": "u3-l-stairs",
          "floor": 3,
          "x": 290,
          "y": 376,
          "stairLabel": "западная лестница у входа"
        },
        "u3-c1": {
          "id": "u3-c1",
          "floor": 3,
          "x": 430,
          "y": 376
        },
        "u3-c2": {
          "id": "u3-c2",
          "floor": 3,
          "x": 595,
          "y": 376
        },
        "u3-c3": {
          "id": "u3-c3",
          "floor": 3,
          "x": 760,
          "y": 376
        },
        "u3-r-stairs": {
          "id": "u3-r-stairs",
          "floor": 3,
          "x": 905,
          "y": 376,
          "stairLabel": "восточная лестница"
        },
        "u3-r-end": {
          "id": "u3-r-end",
          "floor": 3,
          "x": 1025,
          "y": 376
        },
        "u4-l-end": {
          "id": "u4-l-end",
          "floor": 4,
          "x": 165,
          "y": 376
        },
        "u4-l-stairs": {
          "id": "u4-l-stairs",
          "floor": 4,
          "x": 290,
          "y": 376,
          "stairLabel": "западная лестница у входа"
        },
        "u4-c1": {
          "id": "u4-c1",
          "floor": 4,
          "x": 430,
          "y": 376
        },
        "u4-c2": {
          "id": "u4-c2",
          "floor": 4,
          "x": 595,
          "y": 376
        },
        "u4-c3": {
          "id": "u4-c3",
          "floor": 4,
          "x": 760,
          "y": 376
        },
        "u4-r-stairs": {
          "id": "u4-r-stairs",
          "floor": 4,
          "x": 905,
          "y": 376,
          "stairLabel": "восточная лестница"
        },
        "u4-r-end": {
          "id": "u4-r-end",
          "floor": 4,
          "x": 1025,
          "y": 376
        }
      },
      "edges": [
        [
          "u1-l-end",
          "u1-l-stairs"
        ],
        [
          "u1-l-stairs",
          "u1-c1"
        ],
        [
          "u1-c1",
          "u1-c2"
        ],
        [
          "u1-c2",
          "u1-c3"
        ],
        [
          "u1-c3",
          "u1-r-stairs"
        ],
        [
          "u1-r-stairs",
          "u1-r-end"
        ],
        [
          "u2-l-end",
          "u2-l-stairs"
        ],
        [
          "u2-l-stairs",
          "u2-c1"
        ],
        [
          "u2-c1",
          "u2-c2"
        ],
        [
          "u2-c2",
          "u2-c3"
        ],
        [
          "u2-c3",
          "u2-r-stairs"
        ],
        [
          "u2-r-stairs",
          "u2-r-end"
        ],
        [
          "u3-l-end",
          "u3-l-stairs"
        ],
        [
          "u3-l-stairs",
          "u3-c1"
        ],
        [
          "u3-c1",
          "u3-c2"
        ],
        [
          "u3-c2",
          "u3-c3"
        ],
        [
          "u3-c3",
          "u3-r-stairs"
        ],
        [
          "u3-r-stairs",
          "u3-r-end"
        ],
        [
          "u4-l-end",
          "u4-l-stairs"
        ],
        [
          "u4-l-stairs",
          "u4-c1"
        ],
        [
          "u4-c1",
          "u4-c2"
        ],
        [
          "u4-c2",
          "u4-c3"
        ],
        [
          "u4-c3",
          "u4-r-stairs"
        ],
        [
          "u4-r-stairs",
          "u4-r-end"
        ],
        [
          "u1-l-stairs",
          "u2-l-stairs",
          90
        ],
        [
          "u1-r-stairs",
          "u2-r-stairs",
          90
        ],
        [
          "u2-l-stairs",
          "u3-l-stairs",
          90
        ],
        [
          "u2-r-stairs",
          "u3-r-stairs",
          90
        ],
        [
          "u3-l-stairs",
          "u4-l-stairs",
          90
        ],
        [
          "u3-r-stairs",
          "u4-r-stairs",
          90
        ]
      ]
    }
  }
};

export const GK_FLOORS = GK_BUILDINGS.gk.floors;

export const GK_NAV_GRAPH = GK_BUILDINGS.gk.graph;
