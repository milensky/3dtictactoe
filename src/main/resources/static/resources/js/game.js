/* global BABYLON */
var undo;

window.addEventListener('DOMContentLoaded', function () {
    var SIZE = 4;
    var csrfToken = document.querySelector('meta[name="_csrf"]').content;
    var csrfHeader = document.querySelector('meta[name="_csrf_header"]').content;
    var statusLine = document.getElementById('status');

    var state = { human: [], computer: [], outcome: 'IN_PROGRESS' };

    function request(method, url, params) {
        var options = { method: method, headers: {}, credentials: 'same-origin' };
        if (method !== 'GET') {
            options.headers[csrfHeader] = csrfToken;
            options.headers['Content-Type'] = 'application/x-www-form-urlencoded';
            options.body = new URLSearchParams(params || {}).toString();
        }
        return fetch(url, options).then(function (response) {
            if (!response.ok) {
                return response.text().then(function (text) {
                    throw new Error(text || response.statusText);
                });
            }
            return response.json();
        });
    }

    var canvas = document.getElementById('renderCanvas');
    var engine = new BABYLON.Engine(canvas, true);
    var scene = new BABYLON.Scene(engine);

    var camera = new BABYLON.ArcRotateCamera('Camera', 1, 1, 1, new BABYLON.Vector3(0, 0, 0), scene);
    camera.attachControl(canvas, true);
    camera.lowerBetaLimit = 0.1;
    camera.upperBetaLimit = (Math.PI / 2) * 0.99;
    camera.lowerRadiusLimit = 40;
    new BABYLON.HemisphericLight('hemi', new BABYLON.Vector3(0, 1, 0), scene);

    function material(name, r, g, b) {
        var m = new BABYLON.StandardMaterial(name, scene);
        m.diffuseColor = new BABYLON.Color3(r, g, b);
        m.alpha = 0.25;
        return m;
    }

    var materialFree = material('free', 0, 1, 0);         // green
    var materialHuman = material('human', 1, 0, 0);       // red
    var materialComputer = material('computer', 0, 0, 1); // blue

    var boxes = [];

    function onBoxPicked(evt) {
        var box = evt.meshUnderPointer;
        if (box.clicked) {
            return;
        }
        box.clicked = true;
        box.material = materialHuman;
        statusLine.textContent = 'Thinking…';
        request('POST', 'statusupdate', { clicked: box.id })
            .then(redraw)
            .catch(function (error) {
                console.log('Move rejected: ' + error.message);
                redraw(state);
            });
    }

    for (var x = 0; x < SIZE; x++) {
        for (var y = 0; y < SIZE; y++) {
            for (var z = 0; z < SIZE; z++) {
                var b = BABYLON.Mesh.CreateBox(x + ':' + y + ':' + z, 1.8, scene, true);
                b.position.x = x * 4;
                b.position.y = y * 4;
                b.position.z = z * 4;
                b.clicked = false;
                b.material = materialFree;
                b.actionManager = new BABYLON.ActionManager(scene);
                b.actionManager.registerAction(
                    new BABYLON.ExecuteCodeAction(BABYLON.ActionManager.OnPickTrigger, onBoxPicked));
                boxes.push(b);
            }
        }
    }

    function redraw(newState) {
        state = newState;
        var over = state.outcome !== 'IN_PROGRESS';
        boxes.forEach(function (box) {
            if (state.human.indexOf(box.id) >= 0) {
                box.material = materialHuman;
                box.clicked = true;
            } else if (state.computer.indexOf(box.id) >= 0) {
                box.material = materialComputer;
                box.clicked = true;
            } else {
                box.material = materialFree;
                box.clicked = over;
            }
        });
        var messages = {
            IN_PROGRESS: 'Your move (red).',
            HUMAN_WON: 'You win!',
            COMPUTER_WON: 'The computer wins!',
            DRAW: 'Draw.'
        };
        statusLine.textContent = messages[state.outcome] || '';
    }

    undo = function () {
        request('POST', 'undo').then(redraw).catch(function (error) {
            console.log('Undo failed: ' + error.message);
        });
    };

    request('GET', 'loadgame').then(redraw).catch(function (error) {
        console.log('Could not load game: ' + error.message);
    });

    engine.runRenderLoop(function () {
        scene.render();
    });

    window.addEventListener('resize', function () {
        engine.resize();
    });
});
