PO DUAL ENGINE ANALYZER V4.0 — ANDROID LIVE SCREEN

Энэ төсөл нь олдсон V4.0 HTML анализын эхийг хэвээр хадгалж, Android MediaProjection дэлгэц capture bridge нэмсэн туршилтын Android wrapper юм. Лааны зураг таних болон DUAL ENGINE-ийн үндсэн JS алгоритмд зориуд өөрчлөлт оруулаагүй.

ЧУХАЛ ХЯЗГААРЛАЛТ
- Android дэлгэцийн capture нь зөвхөн хэрэглэгчийн зөвшөөрлөөр ажиллана.
- Pocket Option болон анализаторыг Split Screen горимд зэрэг харуулах шаардлагатай. Зарим утас/Android хувилбар Split Screen-ийг дэмжихгүй байж болно.
- Эхний туршилтаар crop X/Y/W/H-ийг chart харагдаж буй хэсэгт тааруулна.
- Дэлгэцийн frame-ийг 650 мс орчим тутамд шинжилнэ. Энэ нь платформын API биш; бодит сигналын баталгаа биш.
- Энэ нь одоогоор гарын үсэгтэй release APK биш, source project. APK-г GitHub Actions-аар build хийхээр тохируулсан.

APK BUILD
1. Энэ ZIP-ийг GitHub repository болгон байршуул.
2. Actions → Build Android APK → Run workflow.
3. Дууссаны дараа Artifacts хэсгээс PO-Dual-Engine-V4-Android-APK тат.
4. APK-г Android дээр суулгахдаа зөвхөн өөрийн build-д итгэж, Android-ийн install permission-ийг зөвшөөр.

Утас дээр ажиллуулах
1. Апп нээгээд ДЭЛГЭЦ ХОЛБОХ дар.
2. Android-ийн screen capture зөвшөөрлийг зөвшөөр.
3. Recent Apps-оос Pocket Option болон анализаторыг Split Screen-д оруул.
4. Chart-ийн хүрээг crop тохиргоогоор тааруул.
5. 🔊 ДУУ ИДЭВХЖҮҮЛЭХ дар.
6. Demo дансанд олон удаа шалгаж байж ашигла.
