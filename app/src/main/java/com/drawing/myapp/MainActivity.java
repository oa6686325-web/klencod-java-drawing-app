<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
    <title>لوحة الرسم</title>
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; user-select: none; }
        body { display: flex; flex-direction: column; height: 100vh; font-family: sans-serif; background: #f0f0f0; overflow: hidden; }
        
        #toolbar {
            display: flex; flex-wrap: wrap; gap: 10px; padding: 10px;
            background: #fff; box-shadow: 0 2px 5px rgba(0,0,0,0.1); z-index: 10;
            align-items: center; justify-content: center;
        }
        
        button, input[type="color"], input[type="range"] {
            padding: 8px 12px; border: 1px solid #ccc; border-radius: 5px;
            background: white; cursor: pointer; font-size: 14px;
        }
        
        button:active { background: #e0e0e0; }
        .active { background: #007bff; color: white; border-color: #007bff; }

        #canvas-container { flex: 1; position: relative; overflow: hidden; background: white; }
        
        /* إصلاح مهم جداً: منع المتصفح من التمرير عند الرسم */
        canvas { 
            display: block; 
            cursor: crosshair; 
            touch-action: none; 
        }
    </style>
</head>
<body>

    <div id="toolbar">
        <input type="color" id="colorPicker" value="#000000" title="اللون">
        <input type="range" id="brushSize" min="1" max="50" value="5" title="حجم الفرشاة">
        <button id="eraserBtn">🧽 ممحاة</button>
        <button id="clearBtn">🗑️ مسح الكل</button>
        <button id="saveBtn">💾 حفظ الصورة</button>
    </div>

    <div id="canvas-container">
        <canvas id="drawingCanvas"></canvas>
    </div>

    <script>
        const canvas = document.getElementById('drawingCanvas');
        const ctx = canvas.getContext('2d');
        const container = document.getElementById('canvas-container');
        
        const colorPicker = document.getElementById('colorPicker');
        const brushSize = document.getElementById('brushSize');
        const eraserBtn = document.getElementById('eraserBtn');
        const clearBtn = document.getElementById('clearBtn');
        const saveBtn = document.getElementById('saveBtn');

        let isDrawing = false;
        let isEraser = false;
        let lastX = 0;
        let lastY = 0;

        function resizeCanvas() {
            const imageData = canvas.toDataURL();
            canvas.width = container.clientWidth;
            canvas.height = container.clientHeight;
            
            const img = new Image();
            img.onload = () => {
                ctx.drawImage(img, 0, 0);
                // إعدادات الفرشاة بعد تغيير الحجم
                ctx.lineCap = 'round';
                ctx.lineJoin = 'round';
            };
            img.src = imageData;
        }

        window.addEventListener('resize', resizeCanvas);
        resizeCanvas();

        function getCoords(e) {
            const rect = canvas.getBoundingClientRect();
            return {
                x: e.clientX - rect.left,
                y: e.clientY - rect.top
            };
        }

        function startDrawing(e) {
            isDrawing = true;
            const coords = getCoords(e);
            lastX = coords.x;
            lastY = coords.y;
        }

        function draw(e) {
            if (!isDrawing) return;
            
            // منع التمرير في بعض المتصفحات القديمة
            if (e.cancelable) e.preventDefault(); 

            const coords = getCoords(e);
            
            ctx.beginPath();
            ctx.moveTo(lastX, lastY);
            ctx.lineTo(coords.x, coords.y);
            
            ctx.lineWidth = brushSize.value;
            ctx.strokeStyle = isEraser ? '#ffffff' : colorPicker.value;
            
            ctx.stroke();
            
            lastX = coords.x;
            lastY = coords.y;
        }

        function stopDrawing() {
            isDrawing = false;
        }

        canvas.addEventListener('pointerdown', startDrawing);
        canvas.addEventListener('pointermove', draw);
        canvas.addEventListener('pointerup', stopDrawing);
        canvas.addEventListener('pointerleave', stopDrawing);

        eraserBtn.addEventListener('click', () => {
            isEraser = !isEraser;
            eraserBtn.classList.toggle('active', isEraser);
        });

        clearBtn.addEventListener('click', () => {
            if(confirm('هل أنت متأكد من مسح اللوحة بالكامل؟')) {
                ctx.clearRect(0, 0, canvas.width, canvas.height);
            }
        });

        saveBtn.addEventListener('click', () => {
            const link = document.createElement('a');
            link.download = 'my-drawing.png';
            link.href = canvas.toDataURL('image/png');
            link.click();
        });
    </script>
</body>
</html>