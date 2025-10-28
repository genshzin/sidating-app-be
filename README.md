1. Apa itu Test Plan dan Thread Group pada JMeter?
    
    Test Plan pada JMeter adalah wadah atau cetak biru utama untuk seluruh skenario pengujian kinerja. Ini mendefinisikan langkah-langkah yang akan dijalankan oleh JMeter, berisi satu atau lebih Thread Group, pengontrol logika, sampler, listener, timer, dan elemen konfigurasi lainnya. Test Plan mengatur semua elemen ini secara hierarkis dan menjelaskan apa yang akan diuji dan bagaimana pengujian tersebut akan dilakukan. 
    
    Sementara itu, Thread Group adalah elemen paling dasar dalam sebuah Test Plan yang berfungsi untuk mengontrol jumlah pengguna virtual yang akan mensimulasikan beban pada aplikasi. Di dalam Thread Group inilah semua elemen pengujian, seperti Sampler (permintaan) dan Logic Controller (pengendali alur), ditempatkan. Setiap thread dalam Thread Group mewakili satu pengguna virtual yang akan mengeksekusi serangkaian tindakan yang sudah ditentukan secara mandiri. Pengaturan pada Thread Group memungkinkan untuk mengontrol jumlah thread (pengguna), periode ramp-up (waktu untuk menjalankan semua thread), dan jumlah perulangan pengujian. 

    ref: 
    
    https://www.tutorialspoint.com/jmeter/jmeter_build_test_plan.htm

    https://www.geeksforgeeks.org/software-testing/thread-group-in-jmeter/


2. Pada saat membuat HTTP Header Manager, Anda menambahkan header dengan name “content-type” dan value “application/json”. Mengapa Anda melakukan langkah tersebut?
    Menambahkan header dengan name "Content-Type" dan value "application/json" pada HTTP Header Manager bertujuan untuk memberi tahu server bahwa data yang dikirimkan dalam body permintaan (misalnya dalam permintaan POST atau PUT) diformat dalam bentuk JSON. Langkah ini sangat penting saat menguji API berbasis REST yang mengharapkan data dalam format JSON. Jika header ini tidak disertakan, server tidak dapat memproses payload yang dikirim yang dapat mengakibatkan kode kesalahan seperti 415 "Unsupported Media Type". Dengan demikian, konfigurasi ini memastikan bahwa JMeter mengirimkan permintaan HTTP yang valid dan sesuai dengan ekspektasi server sehingga pengujian dapat berjalan dengan sukses. Elemen HTTP Header Manager juga memungkinkan untuk menerapkan header ini secara konsisten ke semua permintaan dalam satu Thread Group, sehingga tidak perlu mengaturnya satu per satu untuk setiap permintaan HTTP.

    REF:

    https://devqa.io/jmeter-tutorial-testing-rest-web-services/

    https://www.geeksforgeeks.org/software-testing/how-to-use-jmeters-http-header-manager/



3. Apa itu JSON Extractor? Sebutkan semua kegunaannya di Test Plan ini!
    JSON Extractor adalah sebuah alat yang digunakan untuk memilah atau mengambil data spesifik dari sebuah dokumen JSON. JSON sendiri merupakan format pertukaran data berbasis teks yang umum dipakai oleh API atau layanan web. Dengan JSON Extractor, pengguna bisa menargetkan nilai tertentu dari respons JSON untuk validasi, menyimpan data untuk penggunaan selanjutnya, atau mengirimkan nilai-nilai tersebut di antara permintaan dalam sebuah skenario uji coba. Dalam perangkat pengujian kinerja seperti JMeter, JSON Extractor memainkan peran penting dalam mengotomatisasi pengujian API serta memvalidasi performanya. Alat ini memungkinkan pemrosesan respons data yang kompleks menjadi data terstruktur yang mudah diakses. Pada test plan ini digunakan untukm mengambil ID Post yang baru dibuat. Setelah menjalankan sampler "Create Post", JSON Extractor digunakan untuk mengekstrak nilai id dari response JSON dan menyimpannya ke variabel (misal: ${idPost}). Variabel ini kemudian digunakan pada request selanjutnya seperti "Get Post", "Update Post", dan assertion.

    Ref: 

    https://loadium.com/blog/how-to-use-json-extractor-in-jmeter


4. Apa itu Assertions dalam JMeter? Sebutkan contoh 3 Assertions dan kegunaannya!
    
    Assertions dalam JMeter adalah elemen yang digunakan untuk memvalidasi respons yang diterima dari server setelah sebuah permintaan (sampler) dikirimkan. Sederhananya, assertion berfungsi untuk membandingkan hasil yang diharapkan dengan hasil aktual dari respons server. Apabila respons yang diterima tidak sesuai dengan kriteria yang ditentukan dalam assertion, maka sampler akan ditandai sebagai gagal. Ini sangat penting dalam pengujian performa untuk memastikan bahwa server tidak hanya merespons dengan cepat, tetapi juga merespons dengan data yang benar. 

    Berikut adalah tiga contoh assertion dalam JMeter beserta kegunaannya.
    1. Response Assertion

        Assertion ini adalah salah satu yang paling umum digunakan dan berfungsi untuk memverifikasi isi dari respons yang diterima dari server. Kita dapat memeriksa apakah respons berisi teks, cocok dengan pola tertentu (menggunakan regular expression), atau memiliki kode status (HTTP status code) yang diharapkan. Misalnya, dalam pengujian sebuah halaman login, kita bisa menggunakan Response Assertion untuk memastikan bahwa respons yang sukses berisi teks "Selamat datang" atau "Berhasil masuk". Jika respons yang diterima tidak mengandung teks tersebut, assertion akan gagal yg menandakan adanya masalah. 

    2. Duration Assertion

        Duration Assertion digunakan untuk memastikan bahwa respons dari server diterima dalam batas waktu yang ditentukan. Hal ini sangat berguna dalam pengujian performa untuk mengukur kecepatan respons server. Kita dapat menetapkan ambang batas waktu (dalam milidetik) yang diizinkan untuk setiap permintaan. Apabila waktu respons melebihi ambang batas ini, assertion akan gagal, menandakan bahwa performa server tidak memenuhi spesifikasi yang diinginkan. Contohnya, kita bisa mengatur batas waktu 500 milidetik,, jika respons memakan waktu 501 milidetik atau lebih, tes akan ditandai sebagai gagal. 
    
    3. JSON Assertion

        JSON Assertion tersedia untuk memvalidasi struktur dan nilai dari respons yang berformat JSON. Pengujian terhadap data yang dikirim oleh API semakin umum, dan JSON Assertion memungkinkan kita untuk mengekstrak dan memvalidasi nilai dari objek JSON menggunakan ekspresi JSONPath. Sebagai contoh, jika respons JSON berisi data pengguna, kita bisa menggunakan JSON Assertion untuk memastikan bahwa nama pengguna ("firstName") memiliki nilai yang diharapkan, seperti "John". Ini memastikan bahwa server tidak hanya mengembalikan data yang valid, tetapi juga mengembalikan data yang benar. 

    ref: 
    
    https://www.geeksforgeeks.org/java/assertions-in-jmeter/
    
    https://blog.octoperf.com/jmeter-assertions-the-ultimate-guide/


5. Apa itu Number of Threads dan Ramp-up Period? Apa hubungan antar keduanya?

    Number of Threads mengacu pada jumlah pengguna virtual atau konkurensi yang akan disimulasikan. Setiap thread bertindak sebagai satu pengguna yang menjalankan serangkaian tugas atau permintaan tertentu. Sebagai contoh, jika diset ke 100 threads, itu berarti alat uji akan mensimulasikan 100 pengguna yang berbeda dan aktif secara bersamaan yg memberikan beban pada sistem yang diuji untuk melihat seberapa baik kinerjanya di bawah tekanan. 
    
    Ramp-up Period adalah durasi waktu (dalam detik) yang dibutuhkan untuk memulai semua threads yang ditentukan secara bertahap. Pengaturan ini mencegah semua pengguna virtual memulai permintaan pada saat yang bersamaan yang tdk realistis dalam skenario rl dan dapat membanjiri sistem secara tiba-tiba. Sebaliknya, ramp-up period menyebarkan peluncuran threads secara merata selama periode waktu yang ditentukan. Hal ini memungkinkan sistem untuk beradaptasi dengan peningkatan beban.

    Hubungan antara keduanya sangat erat karena Ramp-up Period secara langsung memengaruhi bagaimana Number of Threads diterapkan. Jika 100 threads dan ramp-up period 100 detik disetel, maka akan ada satu thread yang dimulai setiap detik. Jika ramp-up period dikurangi menjadi 50 detik, maka akan ada dua thread yang dimulai setiap detik. Pengaturan ini penting untuk disesuaikan agar pengujian dapat mensimulasikan skenario beban yang berbeda, seperti lonjakan lalu lintas yang tiba-tiba atau peningkatan beban pengguna yang lebih bertahap. 

    REF:

    https://pflb.us/blog/jmeter-ramp-up-period/

    https://www.blazemeter.com/blog/jmeter-thread-group



6. Gunakan angka 1000 untuk Number of Threads dan 100 untuk Ramp-up Period. Jalankan Test Plan dengan konfigurasi tersebut. Kemudian, perhatikan Summary Report, View Result Tree, Graph Result, dan Assertion Result. Buatlah penjelasan minimal 2 paragraf untuk menjelaskan temuan menarik Anda terhadap hasil-hasil tersebut. Sertakan screenshot dari keempat result tersebut. Sertakan juga info mengenai prosesor, RAM, dan penggunaan hardisk HDD atau SSD dari perangkat Anda. 

    ![summary](https://gitlab.cs.ui.ac.id/apap-2025/praktikum-be/sidating-app-be-2306165553/-/raw/feat/tutorial-6/images/summary.png)

    ![viewres](https://gitlab.cs.ui.ac.id/apap-2025/praktikum-be/sidating-app-be-2306165553/-/raw/feat/tutorial-6/images/viewresult.png)


    ![graph](https://gitlab.cs.ui.ac.id/apap-2025/praktikum-be/sidating-app-be-2306165553/-/raw/feat/tutorial-6/images/graph.png)


    ![assertion](https://gitlab.cs.ui.ac.id/apap-2025/praktikum-be/sidating-app-be-2306165553/-/raw/feat/tutorial-6/images/assertion.png)


    Temuan pertama adalah Error Rate sebesar 49.30% pada sampler "Random Request" yang berkontribusi pada total error 9.86% (terlihat pada Summary Report). Analisis lebih lanjut menunjukkan ini bukanlah kegagalan teknis atau error performa server. Sesuai dengan logika kode yang diimplementasikan, endpoint /random sengaja dirancang menggunakan random.nextBoolean() untuk mengembalikan ResponseEntity.badRequest() (HTTP 400) sekitar 50% dari waktu. JMeter, secara default, mencatat semua response code 4xx (Client Error) dan 5xx (Server Error) sebagai kegagalan. Ini menjelaskan mengapa View Results Tree dipenuhi oleh request yang ditandai merah (gagal), namun Assertion Results tetap kosong yg mengindikasika kegagalan berasal dari status code HTTP, bukan karena assertion konten.

    Temuan kedua adalah Graph Results menunjukkan tren kenaikan yang jelas dan stabil pada garis biru (Average) dan garis merah (Deviation). Pola ini mengindikasikan bahwa sistem mengalami saturasi. Seiring bertambahnya jumlah pengguna aktif selama periode ramp-up, waktu respons rata-rata menjadi semakin lambat dan semakin tidak stabil (deviasi tinggi). Untuk mengisolasi penyebabnya, Summary Report menunjukkan bahwa sampler "Filter Posts by User" adalah endpoint paling lambat dengan waktu respons rata-rata 2808 ms (2.8 detik). Performa lambat ini bisa jadi berkorelasi langsung dengan ukuran responsnya yang sangat besar (rata-rata 183.659 bytes) yang dapat membebani database dengan kueri yang tidak efisien atau membebani jaringan saat mentransfer data dalam jumlah besar.

    Spesifikasi

    - Prosesor (CPU): AMD Ryzen 7 5800H with Radeon Graphics

    - RAM: 16 GB

    - Hardisk: INTEL SSDPEKNU512GZ

    Ref: 
    
    https://www.baeldung.com/jmeter-analyze-results


7. placeholder



8. Sembari menjalankan Test Plan pada nomor 6, perhatikan pergerakan grafik pada JConsole. Buatlah penjelasan minimal 2 paragraf untuk menjelaskan temuan menarik kalian terhadap hasil-hasil tersebut. Sertakan screenshot dari grafik-grafik tersebut.

    ![before](https://gitlab.cs.ui.ac.id/apap-2025/praktikum-be/sidating-app-be-2306165553/-/raw/feat/tutorial-6/images/before.png)

     ![after](https://gitlab.cs.ui.ac.id/apap-2025/praktikum-be/sidating-app-be-2306165553/-/raw/feat/tutorial-6/images/after.png)

    Temuan pertama yang paling jelas adalah korelasi langsung antara jumlah request yang masuk dengan jumlah Live Threads dan CPU Usage. Saat 1000 pengguna virtual mulai mengirimkan request, thread pool pada server aplikasi segera aktif. Jumlah thread melonjak dari 33 ke 194 untuk menangani permintaan yang masuk secara bersamaan (concurrent). Lonjakan thread aktif ini secara langsung memaksa prosesor bekerja lebih keras yang terlihat dari naiknya CPU Usage ke ~9.4% untuk mengeksekusi logika bisnis dari setiap request.

    Temuan kedua terdapat pada grafik Heap Memory Usage. Selain lonjakannya yang signifikan (dari ~62 MB ke ~167 MB), grafik ini menunjukkan pola sawtooth pattern. Kenaikan gradual pada grafik terjadi karena setiap request yang diproses menciptakan objek-objek baru di dalam memori (seperti objek DTO, JSON, atau entitas). Penurunan tajam yang terjadi secara periodik adalah momen di mana Garbage Collector (GC) JVM berjalan. GC secara otomatis membersihkan memori dari objek-objek yang sudah tidak terpakai lagi (misalnya, objek dari request yang sudah selesai dilayani). Pola ini menunjukkan bahwa aplikasi mampu mengelola memorinya dan tidak mengalami memory leak selama load test berlangsung.

9. Apa itu performance testing? Buatlah kesimpulan dari pengerjaan tutorial bagian JMeter & JConsole ini.
    Tentu, berikut adalah jawaban untuk pertanyaan-pertanyaan tersebut, disajikan dalam bentuk paragraf.

    Performance testing adalah sebuah jenis pengujian non-fungsional yang bertujuan untuk menentukan bagaimana sebuah sistem berperilaku ketika berada di bawah beban kerja tertentu. Tujuannya bukan untuk mencari bug fungsional seperti apakah sebuah tombol berfungsi, but untuk menemukan bottleneck. Dalam tutorial ini, performance testing digunakan untuk mengukur seberapa cepat API seperti /api/posts/create merespons dan apakah aplikasi back-end tetap stabil (tidak crash) ketika disimulasikan diakses oleh banyak "user" (disimulasikan oleh Thread Group JMeter) secara bersamaan.

    Kesimpulan dari pengerjaan tutorial ini adalah pemahaman tentang metodologi performance testing. JMeter berperan sebagai alat load simulation yang meniru skenario penggunaan nyata, mulai dari mensimulasikan jumlah pengguna (Thread Group), menjalankan aksi (HTTP Request), mengambil data dari respons (JSON Extractor), hingga memvalidasi respons (Assertion) dan mengumpulkan hasilnya (Listener). Di sisi lain, JConsole berperan sebagai alat real-time monitoring. Saat JMeter memberi beban, kita menggunakan JConsole untuk melihat "dari dalam" apa yang terjadi pada aplikasi Java (proses SidatingAppBeApplication), seperti penggunaan memori (Heap), jumlah threads, dan penggunaan CPU. JMeter memberi tahu kita bahwa aplikasi mungkin lambat di bawah tekanan, sementara JConsole membantu menyelidiki mengapa aplikasi itu lambat dengan menunjukkan dampaknya secara internal.

    ref:

    https://icreativelabs.com/blog/apa-itu-performance-testing-dan-apa-saja-toolsnya
    


10. Bagaimana cara meningkatkan performa hasil performance testing pada aplikasi? Sebutkan minimal tiga strategi optimasi yang dapat dilakukan.

    Optimasi caching untuk mengurangi beban server

    Caching adalah salah satu metode paling efektif untuk meningkatkan kinerja aplikasi, terutama pada API yang sering menerima permintaan yang sama. Dengan menyimpan salinan respons dari permintaan yang sering diakses, server tidak perlu lagi memproses ulang permintaan yang identik, sehingga mengurangi beban kerja dan waktu respons secara signifikan. Optimasi ini bisa dilakukan di beberapa tingkat. Pertama, caching di sisi klien (browser) dapat menyimpan respons untuk permintaan statis, seperti gambar atau skrip, sehingga tidak perlu diunduh ulang. Kedua, caching di sisi server dapat menyimpan hasil dari kueri database yang kompleks atau respons API yang sering diminta. Terakhir, penggunaan Content Delivery Network (CDN) dapat mendistribusikan konten statis ke server yang lebih dekat dengan pengguna, sehingga mengurangi latensi jaringan.

    Optimasi database untuk meningkatkan efisiensi kueri

    Aplikasi web modern sangat bergantung pada interaksi dengan database, dan kueri yang tidak efisien sering kali menjadi penyebab utama masalah performa. Optimasi database mencakup beberapa teknik penting. Pertama, pembuatan indeks yang tepat pada kolom yang sering digunakan dalam pencarian atau penyaringan data dapat mempercepat eksekusi kueri. Indeks berfungsi seperti daftar isi buku, memungkinkan database untuk menemukan data lebih cepat tanpa harus memindai seluruh tabel. Kedua, penggunaan connection pooling dapat mengurangi overhead dalam membangun dan menutup koneksi ke database untuk setiap permintaan API, karena koneksi yang sudah ada dapat digunakan kembali. Ketiga, melakukan analisis dan penyempurnaan kueri yang kompleks atau lambat juga sangat krusial. 

    Penggunaan kompresi data untuk mengurangi ukuran respons

    Mengurangi ukuran data yang dikirimkan antara server dan klien adalah cara lain yang efektif untuk meningkatkan performa, terutama pada API yang menghasilkan respons dalam volume besar. Teknik kompresi data, seperti GZIP atau Brotli, dapat digunakan untuk mengecilkan ukuran respons API. Ketika sebuah permintaan diterima, server mengompres respons sebelum mengirimkannya. Klien (misalnya, browser) kemudian bertanggung jawab untuk melakukan dekompresi data. Proses ini mengurangi waktu yang diperlukan untuk transfer data melalui jaringan, yang sangat menguntungkan bagi pengguna dengan koneksi internet yang lambat. Meskipun kompresi dan dekompresi membutuhkan sedikit penggunaan CPU, manfaat dari kecepatan transfer yang lebih tinggi jauh lebih besar menghasilkan peningkatan pada waktu muat dan respons API. 

    Ref:

    https://blog.dreamfactory.com/ultimate-guide-to-api-latency-and-throughput

    https://www.echoapi.id/blog/bagaimana-cara-meningkatkan-waktu-respon-api-dengan-efisien/
