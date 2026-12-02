// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.extended;

public final class DungeonEvents {
    private DungeonEvents(){}
    // Region order: sewers, prison, caves, city, halls.
    public static final String[] BOSSES={
        "Король крыс","Гнилостный слизень","Панцирный краб",
        "Палач","Безумный алхимик","Проклятый надзиратель",
        "Каменный колосс","Королева пауков","Одержимый шахтёр",
        "Верховный некромант","Проклятый рыцарь","Магический голем",
        "Пожиратель душ","Демонический охотник","Падший страж"
    };
    public static final String[] EVENTS={
        "Нашествие","Заражение","Панцирная угроза","Охота","Нестабильная алхимия",
        "Проклятие","Землетрясение","Паучье логово","Взрывоопасный этаж",
        "Пробуждение мёртвых","Магическая аномалия","Абсолютная тьма"
    };
    public static final int[] EVENT={0,1,2,3,4,5,6,7,8,9,3,10,5,11,10};
    public static final String[] RUMORS={
        "На полу видны следы множества крыс.","На камнях остались едкие пятна.","На полу разбросаны обломки панциря.",
        "В коридорах слышен тяжёлый шаг.","В воздухе пахнет реактивами.","На стенах видны странные оковы.",
        "Под ногами дрожит камень.","В проходах видны нити паутины.","На стенах следы взрывов.",
        "Издалека слышен шёпот мёртвых.","На стенах глубокие следы клинка.","Магические искры пробегают по камню.",
        "В воздухе ощущается чужое присутствие.","Тени здесь необычно густые.","На стенах мерцают древние знаки."
    };
    public static final String[] ABILITIES={
        "Призывает внимание ближайших обычных врагов. Урон и скорость атак растут при низком здоровье.",
        "Отравляет ударами; рядом с ним периодически возникает отравление.",
        "Панцирь снижает физический урон, пока у него больше половины здоровья.",
        "Каждый третий успешный удар усилен; после второго предупреждает о замахе.",
        "Периодически меняет алхимический эффект: холод, яд или слабость.",
        "Удары периодически сковывают героя; рядом возникает временная уязвимость.",
        "Медленные тяжёлые удары и периодические толчки, замедляющие героя поблизости.",
        "Удары периодически опутывают героя; рядом замедляет перемещение.",
        "Предупреждает о взрыве; через следующий ход наносит урон рядом с собой.",
        "Один раз призывает призрака без опыта и награды.",
        "Парирует каждый третий прямой удар; контратака ослабляет героя.",
        "При потере половины здоровья меняет сопротивление: физический урон / прочие источники.",
        "При ударе восстанавливает немного здоровья и периодически ослабляет героя.",
        "Быстро преследует героя; рядом с ним дальность обычного зрения сокращена.",
        "При половине здоровья получает один щит, ускоряет атаки и повышает урон."
    };
    public static final String[] QUESTS={
        "По следам","Дневник алхимика","Проклятая реликвия","Запретный ритуал",
        "Чужой долг","Карантин","Испытание мастера"
    };
    public static final int[] QUEST={0,5,2,6,1,2,4,5,1,3,6,3,4,0,3};
    // Clue counts: some objectives need two separate discoveries.
    public static final int[] CLUES={1,1,1,2,2,2,1};
    public static final boolean[] TOUCH={false,true,true,true,false,true,false};
    public static final boolean[] RETURN={false,false,true,false,false,true,false};
    public static int region(int depth){return Math.max(0,Math.min(4,(depth-1)/5));}
    public static int choose(int depth,java.util.Random rng){return region(depth)*3+rng.nextInt(3);}
    public static boolean valid(int id){return id>=0 && id<BOSSES.length;}
    public static int needed(int kind){return CLUES[kind];}
    public static boolean allClues(int kind,int mask){return (mask & ((1<<needed(kind))-1))==((1<<needed(kind))-1);}
    // 1 rumour, 2 quest active, 3 complete, 4 defeated but outstanding clues, 5 failed optional duel.
    public static int victory(int kind,int mask,boolean duelHit){
        if(kind==6&&!duelHit)return 5;
        return allClues(kind,mask)&&!RETURN[kind]?3:4;
    }
    public static String clue(int kind,int index){
        switch(kind){
            case 0:return "Следы ведут к опасному противнику.";
            case 1:return "Найдена записка: причиной беспорядка стал местный охотник.";
            case 2:return "Найдена проклятая реликвия. Вернитесь к ней после победы.";
            case 3:return index==0?"Первая руна обезврежена.":"Вторая руна обезврежена.";
            case 4:return index==0?"Найдены останки искателя приключений.":"Найдена его последняя запись.";
            case 5:return index==0?"Первый очаг обнаружен.":"Второй очаг обнаружен.";
            default:return "Найдена запись мастера: нанесите хотя бы один удар в ближнем бою.";
        }
    }
}
