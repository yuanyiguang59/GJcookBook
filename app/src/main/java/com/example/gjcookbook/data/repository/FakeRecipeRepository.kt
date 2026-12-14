package com.example.gjcookbook.data.repository

import com.example.gjcookbook.data.model.Difficulty
import com.example.gjcookbook.data.model.Recipe

class FakeRecipeRepository : RecipeRepository {

    private val recipes: List<Recipe> = listOf(
        Recipe(
            id = "tomato-egg",
            title = "番茄炒蛋",
            summary = "家常快手菜，酸甜开胃，十分钟上桌。",
            cookTimeMinutes = 15,
            difficulty = Difficulty.EASY,
            coverColor = 0xFFE85D4C.toInt(),
            ingredients = listOf(
                "鸡蛋 3 个",
                "番茄 2 个",
                "葱花适量",
                "盐、糖、食用油适量",
            ),
            steps = listOf(
                "鸡蛋加少许盐打散，番茄切块。",
                "热锅少油，倒入蛋液炒至半熟盛出。",
                "同锅少油炒番茄至出汁，加盐与少许糖调味。",
                "倒回鸡蛋翻炒均匀，撒葱花即可。",
            ),
        ),
        Recipe(
            id = "braised-pork",
            title = "红烧肉",
            summary = "肥而不腻，酱香浓郁，适合周末慢炖。",
            cookTimeMinutes = 90,
            difficulty = Difficulty.MEDIUM,
            coverColor = 0xFF8B4513.toInt(),
            ingredients = listOf(
                "五花肉 500 克",
                "冰糖 30 克",
                "生姜、大葱、料酒",
                "生抽、老抽、八角适量",
            ),
            steps = listOf(
                "五花肉切块，冷水下锅焯烫去血沫，捞出沥干。",
                "干锅炒糖色至琥珀色，下肉块翻炒上色。",
                "加入葱姜、料酒、生抽、老抽与八角，加水没过肉。",
                "大火烧开转小火炖约 60 分钟，收汁至浓稠。",
            ),
        ),
        Recipe(
            id = "stir-fried-greens",
            title = "清炒时蔬",
            summary = "清淡爽口，保留蔬菜本味，快速配菜。",
            cookTimeMinutes = 10,
            difficulty = Difficulty.EASY,
            coverColor = 0xFF4CAF50.toInt(),
            ingredients = listOf(
                "青菜 300 克（油麦菜或小白菜）",
                "蒜瓣 3 瓣",
                "盐、食用油适量",
            ),
            steps = listOf(
                "青菜洗净沥干，蒜切片。",
                "热锅凉油爆香蒜片。",
                "下入青菜大火快炒，加盐翻匀即可出锅。",
            ),
        ),
        Recipe(
            id = "mapo-tofu",
            title = "麻婆豆腐",
            summary = "麻辣鲜香，豆腐嫩滑，下饭一绝。",
            cookTimeMinutes = 25,
            difficulty = Difficulty.MEDIUM,
            coverColor = 0xFFC62828.toInt(),
            ingredients = listOf(
                "嫩豆腐 1 盒",
                "牛肉末 100 克",
                "豆瓣酱 1 大勺",
                "花椒粉、蒜末、葱花、淀粉适量",
            ),
            steps = listOf(
                "豆腐切块，热水焯一下沥干。",
                "炒香牛肉末，下豆瓣酱与蒜末炒出红油。",
                "加水煮开，放入豆腐轻轻推动，小火焖 3 分钟。",
                "淀粉水勾芡，撒花椒粉与葱花。",
            ),
        ),
        Recipe(
            id = "sweet-sour-ribs",
            title = "糖醋排骨",
            summary = "外酥里嫩，酸甜适口，宴客常备。",
            cookTimeMinutes = 50,
            difficulty = Difficulty.MEDIUM,
            coverColor = 0xFFD84315.toInt(),
            ingredients = listOf(
                "肋排 500 克",
                "醋、白糖、生抽",
                "料酒、生姜、淀粉",
            ),
            steps = listOf(
                "排骨焯水后沥干，裹薄淀粉。",
                "热油炸至金黄捞出。",
                "另起锅调糖醋汁，倒入排骨翻炒裹匀。",
                "小火收汁至亮油即可。",
            ),
        ),
        Recipe(
            id = "garlic-broccoli",
            title = "蒜蓉西兰花",
            summary = "脆嫩清香，蒜香四溢，健康配菜。",
            cookTimeMinutes = 12,
            difficulty = Difficulty.EASY,
            coverColor = 0xFF2E7D32.toInt(),
            ingredients = listOf(
                "西兰花 1 颗",
                "蒜末 2 大勺",
                "盐、食用油、少许蚝油",
            ),
            steps = listOf(
                "西兰花掰小朵，盐水焯烫约 1 分钟捞出。",
                "热锅少油爆香蒜末。",
                "下西兰花快速翻炒，加盐与少许蚝油即可。",
            ),
        ),
        Recipe(
            id = "yuxiang-shredded-pork",
            title = "鱼香肉丝",
            summary = "酸甜微辣，酱香浓郁，经典川味。",
            cookTimeMinutes = 30,
            difficulty = Difficulty.MEDIUM,
            coverColor = 0xFFEF6C00.toInt(),
            ingredients = listOf(
                "猪里脊 200 克",
                "木耳、胡萝卜、青椒",
                "泡椒、蒜末、姜末",
                "糖、醋、生抽、淀粉",
            ),
            steps = listOf(
                "肉丝用料酒、淀粉抓匀腌制；配菜切丝。",
                "调鱼香汁：糖、醋、生抽、淀粉水混合。",
                "滑炒肉丝盛出，再炒配菜与泡椒姜蒜。",
                "倒回肉丝，淋入鱼香汁翻匀出锅。",
            ),
        ),
        Recipe(
            id = "potato-beef-stew",
            title = "土豆炖牛腩",
            summary = "软烂入味，汤浓肉香，暖胃主菜。",
            cookTimeMinutes = 120,
            difficulty = Difficulty.HARD,
            coverColor = 0xFF6D4C41.toInt(),
            ingredients = listOf(
                "牛腩 500 克",
                "土豆 2 个",
                "洋葱、生姜、八角",
                "生抽、老抽、料酒、盐",
            ),
            steps = listOf(
                "牛腩切块焯水，土豆切滚刀块。",
                "炒香洋葱生姜，下牛腩煸炒，加料酒与酱油。",
                "加水没过肉，加八角大火烧开转小火炖 90 分钟。",
                "下土豆再炖 20 分钟，调盐收汁。",
            ),
        ),
        Recipe(
            id = "kung-pao-chicken",
            title = "宫保鸡丁",
            summary = "花生酥香，鸡丁鲜嫩，微辣下饭。",
            cookTimeMinutes = 35,
            difficulty = Difficulty.MEDIUM,
            coverColor = 0xFFBF360C.toInt(),
            ingredients = listOf(
                "鸡胸肉 300 克",
                "花生米 80 克",
                "干辣椒、花椒、葱段",
                "醋、糖、生抽、淀粉",
            ),
            steps = listOf(
                "鸡丁用料酒、淀粉腌制；调宫保汁备用。",
                "热油炸香花生米捞出。",
                "爆香干辣椒与花椒，下鸡丁滑熟。",
                "淋宫保汁，加入花生与葱段快速翻匀。",
            ),
        ),
    )

    override fun getRecipes(): List<Recipe> = recipes

    override fun getRecipeById(id: String): Recipe? = recipes.find { it.id == id }
}
