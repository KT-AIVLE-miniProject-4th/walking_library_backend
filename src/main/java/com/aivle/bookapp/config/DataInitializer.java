package com.aivle.bookapp.config;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.Members;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.repository.MembersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 개발용 샘플 데이터. H2 메모리 DB라 서버를 켤 때마다 새로 넣는다.
 * - 회원 1명: id = 1 (LoginMember 임시 회원)
 * - 도서 10권: 작성자(member) 없음   // ★ 수정 (3권 → 10권)
 * - 표지: static/covers/1.jpg ~ 10.jpg (서버를 재시작해도 항상 보임)
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MembersRepository membersRepository;
    private final BookRepository bookRepository;

    // static/covers/ 폴더는 Spring Boot가 http://localhost:8080/covers/ 로 공개한다
    private static final String COVER_BASE_URL = "http://localhost:8080/covers/";

    @Override
    public void run(String... args) {
        if (membersRepository.count() == 0) {
            Members member = new Members();
            member.setUsername("테스트회원");
            member.setEmail("test@example.com");
            member.setProvider("google");
            member.setProviderId("test");
            membersRepository.save(member);
        }

        if (bookRepository.count() == 0) {
            bookRepository.save(book("1.jpg", "어린 왕자", "생텍쥐페리", "소설",
                    "사막에 불시착한 비행사가 어린 왕자를 만나며 시작되는 이야기입니다."));
            bookRepository.save(book("2.jpg", "별 헤는 밤", "윤동주", "시",
                    "계절이 지나가는 하늘에는 가을로 가득 차 있습니다."));
            bookRepository.save(book("3.jpg", "우주 정거장의 하루", "김에이블", "SF",
                    "궤도 위 정거장에서 보내는 평범하지 않은 하루를 기록했습니다."));

            // ★ 추가 (여기부터) 4일차 시연용 샘플 도서 7권
            bookRepository.save(book("4.jpg", "용용이의 모험", "한별", "판타지",
                    "구름 위 용의 마을에 사는 아기 용 용용이는 아직 불을 뿜지 못한다. "
                            + "어느 날 마을을 지키던 첫 번째 불꽃이 꺼지자, 용용이는 겁이 나면서도 불꽃을 되살릴 재료를 찾아 일곱 개의 섬으로 떠난다. "
                            + "말하는 거북, 길 잃은 별똥별, 심술궂은 바람의 정령을 만나며 용용이는 진짜 용기가 무엇인지 조금씩 배워 간다."));
            bookRepository.save(book("5.jpg", "마지막 도서관의 비밀", "윤서하", "추리/스릴러",
                    "100년 된 동네 도서관이 문을 닫기 전날 밤, 막내 사서 하린은 서가 뒤 벽 틈에서 누렇게 바랜 편지 한 묶음을 발견한다. "
                            + "편지에는 도서관을 세운 사람의 이름과 함께 아무도 몰랐던 약속이 적혀 있다. "
                            + "하린은 마지막 하룻밤 동안 책 사이에 숨겨진 단서를 따라가며 도서관이 지켜 온 비밀에 다가간다."));
            bookRepository.save(book("6.jpg", "화성에서 보낸 편지", "정우주", "SF",
                    "통신 장애로 화성 기지에 혼자 남게 된 연구원 서준은 지구에 있는 여덟 살 딸에게 매일 편지를 쓴다. "
                            + "답장이 오지 않는 날이 이어져도 그는 붉은 하늘과 모래 폭풍, 기지에서 키우는 감자 이야기를 빼놓지 않는다. "
                            + "구조선이 오기까지 남은 300일, 편지는 그를 버티게 하는 단 하나의 이유가 된다."));
            bookRepository.save(book("7.jpg", "편의점의 밤", "이도윤", "소설",
                    "새벽 두 시, 골목 끝 편의점에는 저마다의 사연을 가진 손님들이 찾아온다. "
                            + "야근을 마친 간호사, 시험에 떨어진 수험생, 고양이 사료를 사러 오는 할머니까지. "
                            + "야간 아르바이트생 민호는 계산대 너머로 그들의 짧은 이야기를 들으며, 자신도 모르게 조금씩 달라져 간다."));
            bookRepository.save(book("8.jpg", "봄날의 고백", "최하은", "로맨스",
                    "같은 동아리에서 한 학기를 함께 보낸 지우와 태오는 서로에게 마음이 있으면서도 끝내 말을 꺼내지 못한다. "
                            + "벚꽃이 피고 지는 몇 주 동안 엇갈리는 메시지와 우연한 만남이 이어지고, "
                            + "졸업 공연 날 두 사람은 마침내 각자 준비한 고백을 꺼내 들려 한다."));
            bookRepository.save(book("9.jpg", "오늘도 걷는 사람", "박산책", "에세이",
                    "지친 회사 생활 끝에 하루 한 시간씩 걷기로 결심한 작가의 일 년 기록. "
                            + "매일 지나치던 골목의 오래된 가게, 계절마다 바뀌는 가로수, 공원에서 마주치는 이웃들을 천천히 다시 보게 되면서 "
                            + "작가는 서두르지 않는 삶의 속도를 찾아간다."));
            bookRepository.save(book("10.jpg", "코드로 배우는 생각법", "김개발", "자기계발",
                    "개발자들이 문제를 푸는 방식은 일상에도 그대로 쓸 수 있다. "
                            + "이 책은 큰 문제를 작게 나누기, 하나씩 확인하며 고치기, 실패를 기록하고 다시 시도하기 같은 습관을 쉬운 예시와 함께 소개한다. "
                            + "코딩을 몰라도 생각을 정리하는 새로운 방법을 배울 수 있다."));
            // ★ 추가 (여기까지)
        }
    }

    // cover: src/main/resources/static/covers/ 안의 파일 이름 (AI로 만든 표지를 JPEG로 줄여 넣음)
    private Book book(String cover, String title, String author, String genre, String content) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setGenre(genre);
        book.setContent(content);
        // 프론트(5173)는 coverImageUrl을 <img src>에 그대로 쓰므로 백엔드 전체 주소로 넣는다
        book.setCoverImageUrl(COVER_BASE_URL + cover);
        return book;
    }
}