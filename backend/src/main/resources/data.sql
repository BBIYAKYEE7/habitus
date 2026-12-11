insert into content (content_key, content_value) values
('site', '{"intro":{"ko":"부원 간의 끈끈한 우정을 중심으로 음악적으로 성장하고, 잊지 못할 추억을 만들어가는 고려대학교 세종캠퍼스 공공정책대학 소속 밴드 동아리입니다.","en":"HABITUS is a band club under the College of Public Policy at Korea University Sejong Campus, where members grow musically through strong friendships and create unforgettable memories."},"footerPhone":"01083202922","contactEmail":"habitus.kus@gmail.com","instagramUrl":"https://www.instagram.com/habitus_kus/","youtubeUrl":"https://www.youtube.com/@HABITUSBand","applicationUrl":"https://forms.gle/pKKXoF4TCYLpTJRT9"}'),
('members', '{"vocal":["김경렬","김범준","윤주빈","맹지은","변준영"],"guitar":["김경렬","김도담","변준영","류희민","박현민"],"bass":["김도담","김구현"],"drum":["김경렬","김범준","맹지은"],"keyboard":["김도담","윤주빈","최정민"]}'),
('concerts', '{"2025":{"ko":{"title":"2025 겨울 정기공연","date":"2025년 12월 3일 (화) 20:30","venue":"문화스포츠관 215호","price":"무료 관람","duration":"약 120분 (인터미션 포함)"},"en":{"title":"2025 Winter Concert","date":"Dec 3, 2025 (Tue) 8:30 PM","venue":"Culture & Sports Hall 215","price":"Free","duration":"About 120 min (incl. intermission)"}},"2026":{"ko":{"title":"2026 겨울 정기공연","date":"2026년 11월 20일(금) 19:00","venue":"메디힐 홀","price":"무료","duration":"약 120분 (인터미션 포함)"},"en":{"title":"2026 Winter Concert","date":"Nov 20, 2026 (Fri) 7:00 PM","venue":"Mediheal Hall","price":"Free","duration":"About 120 min (incl. intermission)"}}}'),
('sponsors', '{"2025":[],"2026":[]}'),
('recruit', '{"ko":{"postTitle":"🎸 HABITUS 2025 신입 부원 모집","postDate":"2025.02.23","description":"음악을 좋아하고, 한 번쯤 무대에 서보고 싶었다면 아비투스가 기다리고 있습니다! 대학시절 잊지못할 낭만적인 추억을 함께 만들어가길 고대합니다!","qualValue":"단과대 무관, 전공 무관, 학번 무관, 나이 무관","periodValue":"2/23 (월) ~ 3/13 (금)","auditionValue":"3/16 (월) ~ 3/20 (금)","sessionValue":"보컬, 기타, 베이스, 드럼, 키보드","methodValue":"구글폼 작성 후 오디션","contactValue":"회장 현민아 (010-3103-0435)","applicationUrl":"https://forms.gle/pKKXoF4TCYLpTJRT9"},"en":{"postTitle":"🎸 HABITUS 2025 New Member Recruitment","postDate":"2025.02.23","description":"If you love music and have always wanted to perform on stage, HABITUS is waiting for you!","qualValue":"Open to all colleges, majors, and years","periodValue":"Feb 23 (Mon) ~ Mar 13 (Fri)","auditionValue":"Mar 16 (Mon) ~ Mar 20 (Fri)","sessionValue":"Vocal, Guitar, Bass, Drums, Keyboard","methodValue":"Fill out Google Form, then audition","contactValue":"President Mina Hyun (010-3103-0435)","applicationUrl":"https://forms.gle/pKKXoF4TCYLpTJRT9"}}'),
('setlists', '{"2025":[],"2026":[]}'),
('notices', '{"ko":[],"en":[]}'),
('homeTexts', '{"ko":{"aboutTitle":"아비투스는","aboutBullets":["대학의 낭만을 느끼고 싶다면","끈끈한 선후배 관계를 원한다면","음악에 대한 열정이 가득하다면","독특한 스펙이 필요하다면"]},"en":{"aboutTitle":"About HABITUS","aboutBullets":["If you want to feel the romance of college life","If you want close senior-junior relationships","If you are passionate about music","If you need unique experiences"]}}')
on conflict (content_key) do nothing;

insert into archive_video (id, name, artist, youtube_url, sort_order) values
('v1','26','윤하','https://www.youtube.com/watch?v=n4x_9rBl2KM',1),
('v2','Butterfly','러브홀릭스','https://www.youtube.com/watch?v=rOKc6yX9O9I',2),
('v3','Drowning','WOODZ','https://www.youtube.com/watch?v=K5JejMSd-Rc',3),
('v4','Free','Ejae','https://www.youtube.com/watch?v=KLnljMY8WYU',4),
('v5','Lost Stars','Adam Levine','https://www.youtube.com/watch?v=NpN75X3JCpg',5),
('v6','She','잔나비','https://www.youtube.com/watch?v=Wq7sHcEwVBM4ULcJ',6),
('v7','T + Tik Tak Toe','실리카겔','https://www.youtube.com/watch?v=94uoV622DDU',7),
('v8','가을밤에 든 생각','잔나비','https://www.youtube.com/watch?v=tE9kF-eXML0',8),
('v9','검을 현','이승윤','https://www.youtube.com/watch?v=quL_xWjSwsI',9),
('v10','고백','델리스파이스','https://www.youtube.com/watch?v=Ejxb3JJnWEQ',10),
('v11','난춘','새소년','https://www.youtube.com/watch?v=Gngn3wuTfIo',11),
('v12','멋진 헛간','오대천왕','https://www.youtube.com/watch?v=HlnVIVqZomQ',12),
('v13','무제','브로큰 발렌타인','https://www.youtube.com/watch?v=_vQUNg36kk8',13),
('v14','입춘','한로로','https://www.youtube.com/watch?v=F8G4hwRWPjI',14),
('v15','흰수염고래','YB',null,15)
on conflict (id) do nothing;
