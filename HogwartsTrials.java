import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class HogwartsTrials {

    public static void main(String[] args) throws Exception {
        String portValue = System.getenv("PORT");
        int port = portValue == null ? 8080 : Integer.parseInt(portValue);

        HttpServer server =
                HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/", HogwartsTrials::showWebsite);

        server.setExecutor(null);
        server.start();

        System.out.println("Hogwarts Trials is running on port " + port);
    }

    private static void showWebsite(HttpExchange exchange) throws IOException {

        String html = """
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Hogwarts Trials</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background-color: white;
            margin: 0;
            color: black;
        }

        header {
            background-color: #651f1f;
            color: white;
            text-align: center;
            padding: 25px;
        }

        nav {
            background-color: #d5ad3b;
            text-align: center;
            padding: 10px;
            border-bottom: 2px solid black;
        }

        nav button {
            margin: 5px;
            padding: 10px 15px;
            background-color: white;
            border: 2px solid black;
            font-weight: bold;
            cursor: pointer;
        }

        main {
            max-width: 800px;
            margin: 25px auto;
            padding: 15px;
        }

        .page {
            display: none;
            border: 2px solid #651f1f;
            padding: 20px;
        }

        .active {
            display: block;
        }

        h1, h2 {
            color: #651f1f;
        }

        header h1 {
            color: white;
        }

        .answer {
            display: block;
            width: 100%;
            max-width: 500px;
            padding: 10px;
            margin: 8px 0;
            text-align: left;
            background-color: white;
            border: 1px solid black;
            cursor: pointer;
        }

        .answer:hover {
            background-color: #eeeeee;
        }

        .gameButton {
            padding: 10px 15px;
            background-color: #651f1f;
            color: white;
            border: 2px solid black;
            cursor: pointer;
            margin-top: 10px;
        }

        .scoreBox {
            background-color: #eeeeee;
            border: 1px solid black;
            padding: 10px;
            margin-bottom: 15px;
            max-width: 400px;
        }

        #snitchArea {
            height: 350px;
            background-color: #6fa255;
            border: 4px solid black;
            margin-top: 15px;
            position: relative;
            overflow: hidden;
        }

        #snitch {
            width: 50px;
            height: 50px;
            background-color: gold;
            border: 3px solid #866b00;
            border-radius: 50%;
            position: absolute;
            display: none;
            cursor: pointer;
        }

        .feedback {
            font-weight: bold;
            margin-top: 10px;
            min-height: 25px;
        }

        footer {
            text-align: center;
            background-color: #dddddd;
            padding: 15px;
            margin-top: 30px;
            border-top: 2px solid black;
        }
    </style>
</head>

<body>

<header>
    <h1>Hogwarts Trials</h1>
    <p>A Harry Potter Minigame Website</p>
</header>

<nav>
    <button onclick="showPage('home')">Home</button>
    <button onclick="showPage('quotes')">Who Said It?</button>
    <button onclick="showPage('spells')">Spell Casting</button>
    <button onclick="showPage('snitchPage')">Catch the Snitch</button>
    <button id="finalScoreNav" onclick="showPage('finalScorePage')" style="display: none;">Final Score</button>
</nav>

<main>

    <div id="home" class="page active">
        <h2>Welcome to Hogwarts Trials!</h2>

        <p>
            This website has three simple Harry Potter minigames.
            Use the buttons at the top to choose a game.
        </p>

        <ul>
            <li><b>Who Said It?</b> - Guess which character said the quote.</li>
            <li><b>Spell Casting</b> - Pick the correct spell for each situation.</li>
            <li><b>Catch the Snitch</b> - Catch the Golden Snitch before time runs out.</li>
        </ul>
    </div>


    <div id="quotes" class="page">
        <h2>Who Said It?</h2>

        <div class="scoreBox">
            Score: <span id="quoteScore">0</span> / 5
        </div>

        <h3 id="quoteQuestion"></h3>

        <div id="quoteAnswers"></div>

        <div id="quoteFeedback" class="feedback"></div>

        <button class="gameButton" onclick="nextQuote()">Next Question</button>
    </div>


    <div id="spells" class="page">
        <h2>Spell Casting Challenge</h2>

        <div class="scoreBox">
            Score: <span id="spellScore">0</span> / 5
        </div>

        <h3 id="spellQuestion"></h3>

        <div id="spellAnswers"></div>

        <div id="spellFeedback" class="feedback"></div>

        <button class="gameButton" onclick="nextSpell()">Next Question</button>
    </div>


    <div id="snitchPage" class="page">
        <h2>Catch the Snitch!</h2>

        <p>Click the Golden Snitch as many times as you can in 15 seconds.</p>

        <div class="scoreBox">
            Score: <span id="snitchScore">0</span>
            |
            Time: <span id="snitchTime">15</span>
        </div>

        <button class="gameButton" id="startButton" onclick="startSnitchGame()">
            Start Game
        </button>

        <div id="snitchArea">
            <button id="snitch" onclick="catchSnitch()"></button>
        </div>

        <div id="snitchMessage" class="feedback"></div>
    </div>


    <div id="finalScorePage" class="page">
        <h2>Final Score</h2>

        <div class="scoreBox">
            <p>Who Said It?: <span id="finalQuoteScore">0</span> / 5</p>
            <p>Spell Casting: <span id="finalSpellScore">0</span> / 5</p>
            <p>Catch the Snitch: <span id="finalSnitchScore">0</span></p>
            <p><b>Overall Score: <span id="overallScore">0</span></b></p>
        </div>

        <button class="gameButton" onclick="resetAllGames()">Play Again</button>
    </div>

</main>

<footer>
    Hogwarts Trials - English Final Project
</footer>


<script>

    function showPage(pageName) {

        const pages = document.getElementsByClassName("page");

        for (let i = 0; i < pages.length; i++) {
            pages[i].classList.remove("active");
        }

        document.getElementById(pageName).classList.add("active");
    }


    // WHO SAID IT

    const quoteQuestions = [

        {
            question: '"Always."',
            answers: ["Severus Snape", "Harry Potter", "Ron Weasley", "Hagrid"],
            correct: "Severus Snape"
        },

        {
            question: '"Yer a wizard, Harry."',
            answers: ["Dumbledore", "Hagrid", "Sirius Black", "Lupin"],
            correct: "Hagrid"
        },

        {
            question: '"My father will hear about this!"',
            answers: ["Ron Weasley", "Harry Potter", "Draco Malfoy", "Neville Longbottom"],
            correct: "Draco Malfoy"
        },

        {
            question: '"It does not do to dwell on dreams and forget to live."',
            answers: ["Dumbledore", "Snape", "Sirius Black", "McGonagall"],
            correct: "Dumbledore"
        },

        {
            question: '"It is our choices that show what we truly are."',
            answers: ["Hagrid", "Dumbledore", "Harry Potter", "Hermione"],
            correct: "Dumbledore"
        }
    ];

    let quoteNumber = 0;
    let quotePoints = 0;
    let quoteAnswered = false;
    let quoteFinished = false;


    function loadQuote() {

        if (quoteNumber >= quoteQuestions.length) {

            document.getElementById("quoteQuestion").innerHTML =
                "Finished! Your score was " + quotePoints + " out of 5.";

            document.getElementById("quoteAnswers").innerHTML = "";

            document.getElementById("quoteFeedback").innerHTML =
                "You finished Who Said It?";

            quoteFinished = true;
            updateTotalScore();

            return;
        }

        quoteAnswered = false;

        document.getElementById("quoteFeedback").innerHTML = "";

        let question = quoteQuestions[quoteNumber];

        document.getElementById("quoteQuestion").innerHTML =
            question.question;

        let answerArea = document.getElementById("quoteAnswers");

        answerArea.innerHTML = "";

        for (let i = 0; i < question.answers.length; i++) {

            let button = document.createElement("button");

            button.className = "answer";

            button.innerHTML = question.answers[i];

            button.onclick = function() {
                checkQuote(question.answers[i]);
            };

            answerArea.appendChild(button);
        }
    }


    function checkQuote(answer) {

        if (quoteAnswered) {
            return;
        }

        quoteAnswered = true;

        if (answer === quoteQuestions[quoteNumber].correct) {

            quotePoints++;

            document.getElementById("quoteScore").innerHTML =
                quotePoints;

            document.getElementById("quoteFeedback").innerHTML =
                "Correct!";
        }

        else {

            document.getElementById("quoteFeedback").innerHTML =
                "Incorrect. The answer was " +
                quoteQuestions[quoteNumber].correct + ".";
        }
    }


    function nextQuote() {

        if (!quoteAnswered) {

            document.getElementById("quoteFeedback").innerHTML =
                "Choose an answer first.";

            return;
        }

        quoteNumber++;

        loadQuote();
    }



    // SPELL CASTING

    const spellQuestions = [

        {
            question: "A Dementor is coming toward you. Which spell do you use?",
            answers: ["Lumos", "Expecto Patronum", "Accio", "Alohomora"],
            correct: "Expecto Patronum"
        },

        {
            question: "You need to unlock a locked door.",
            answers: ["Expelliarmus", "Lumos", "Alohomora", "Accio"],
            correct: "Alohomora"
        },

        {
            question: "You are in a dark room and need light.",
            answers: ["Lumos", "Accio", "Alohomora", "Expelliarmus"],
            correct: "Lumos"
        },

        {
            question: "You want to disarm another wizard.",
            answers: ["Expecto Patronum", "Accio", "Expelliarmus", "Lumos"],
            correct: "Expelliarmus"
        },

        {
            question: "Your broom is far away and you want it to come to you.",
            answers: ["Accio", "Lumos", "Alohomora", "Expelliarmus"],
            correct: "Accio"
        }
    ];

    let spellNumber = 0;
    let spellPoints = 0;
    let spellAnswered = false;
    let spellFinished = false;


    function loadSpell() {

        if (spellNumber >= spellQuestions.length) {

            document.getElementById("spellQuestion").innerHTML =
                "Finished! Your score was " + spellPoints + " out of 5.";

            document.getElementById("spellAnswers").innerHTML = "";

            document.getElementById("spellFeedback").innerHTML =
                "You finished the Spell Casting Challenge.";

            spellFinished = true;
            updateTotalScore();

            return;
        }

        spellAnswered = false;

        document.getElementById("spellFeedback").innerHTML = "";

        let question = spellQuestions[spellNumber];

        document.getElementById("spellQuestion").innerHTML =
            question.question;

        let answerArea = document.getElementById("spellAnswers");

        answerArea.innerHTML = "";

        for (let i = 0; i < question.answers.length; i++) {

            let button = document.createElement("button");

            button.className = "answer";

            button.innerHTML = question.answers[i];

            button.onclick = function() {
                checkSpell(question.answers[i]);
            };

            answerArea.appendChild(button);
        }
    }


    function checkSpell(answer) {

        if (spellAnswered) {
            return;
        }

        spellAnswered = true;

        if (answer === spellQuestions[spellNumber].correct) {

            spellPoints++;

            document.getElementById("spellScore").innerHTML =
                spellPoints;

            document.getElementById("spellFeedback").innerHTML =
                "Correct!";
        }

        else {

            document.getElementById("spellFeedback").innerHTML =
                "Incorrect. The answer was " +
                spellQuestions[spellNumber].correct + ".";
        }
    }


    function nextSpell() {

        if (!spellAnswered) {

            document.getElementById("spellFeedback").innerHTML =
                "Choose an answer first.";

            return;
        }

        spellNumber++;

        loadSpell();
    }



    // CATCH THE SNITCH

    let snitchPoints = 0;
    let snitchSeconds = 15;
    let snitchRunning = false;
    let snitchFinished = false;
    let timer;


    function startSnitchGame() {

        snitchPoints = 0;
        snitchSeconds = 15;
        snitchRunning = true;
        snitchFinished = false;

        document.getElementById("snitchScore").innerHTML = 0;
        document.getElementById("snitchTime").innerHTML = 15;

        document.getElementById("snitchMessage").innerHTML =
            "Go!";

        document.getElementById("snitch").style.display =
            "block";

        document.getElementById("startButton").disabled = true;

        moveSnitch();


        timer = setInterval(function() {

            snitchSeconds--;

            document.getElementById("snitchTime").innerHTML =
                snitchSeconds;

            if (snitchSeconds <= 0) {

                clearInterval(timer);

                snitchRunning = false;

                document.getElementById("snitch").style.display =
                    "none";

                document.getElementById("startButton").disabled =
                    false;

                document.getElementById("startButton").innerHTML =
                    "Play Again";

                document.getElementById("snitchMessage").innerHTML =
                    "Time is up! Final score: " + snitchPoints;

                snitchFinished = true;
                updateTotalScore();
            }

        }, 1000);
    }


    function catchSnitch() {

        if (!snitchRunning) {
            return;
        }

        snitchPoints++;

        document.getElementById("snitchScore").innerHTML =
            snitchPoints;

        moveSnitch();
    }


    function moveSnitch() {

        let area = document.getElementById("snitchArea");

        let snitch = document.getElementById("snitch");

        let maxX = area.clientWidth - 60;

        let maxY = area.clientHeight - 60;

        let x = Math.floor(Math.random() * maxX);

        let y = Math.floor(Math.random() * maxY);

        snitch.style.left = x + "px";

        snitch.style.top = y + "px";
    }


    // FINAL SCORE

    function updateTotalScore() {

        if (quoteFinished && spellFinished && snitchFinished) {

            let total = quotePoints + spellPoints + snitchPoints;

            document.getElementById("finalQuoteScore").innerHTML =
                quotePoints;

            document.getElementById("finalSpellScore").innerHTML =
                spellPoints;

            document.getElementById("finalSnitchScore").innerHTML =
                snitchPoints;

            document.getElementById("overallScore").innerHTML =
                total;

            document.getElementById("finalScoreNav").style.display =
                "inline-block";

            showPage("finalScorePage");
        }
    }


    function resetAllGames() {

        clearInterval(timer);

        quoteNumber = 0;
        quotePoints = 0;
        quoteAnswered = false;
        quoteFinished = false;

        spellNumber = 0;
        spellPoints = 0;
        spellAnswered = false;
        spellFinished = false;

        snitchPoints = 0;
        snitchSeconds = 15;
        snitchRunning = false;
        snitchFinished = false;

        document.getElementById("quoteScore").innerHTML = "0";
        document.getElementById("spellScore").innerHTML = "0";
        document.getElementById("snitchScore").innerHTML = "0";
        document.getElementById("snitchTime").innerHTML = "15";

        document.getElementById("quoteFeedback").innerHTML = "";
        document.getElementById("spellFeedback").innerHTML = "";
        document.getElementById("snitchMessage").innerHTML = "";

        document.getElementById("snitch").style.display = "none";

        document.getElementById("startButton").disabled = false;
        document.getElementById("startButton").innerHTML = "Start Game";

        document.getElementById("finalScoreNav").style.display = "none";

        loadQuote();
        loadSpell();

        showPage("home");
    }


    loadQuote();

    loadSpell();

</script>

</body>
</html>
""";

        byte[] response = html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");

        exchange.sendResponseHeaders(200, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
