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
 * - 도서 3권: 작성자(member) 없음
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final MembersRepository membersRepository;
    private final BookRepository bookRepository;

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
            bookRepository.save(book("어린 왕자", "생텍쥐페리", "소설",
                    "사막에 불시착한 비행사가 어린 왕자를 만나며 시작되는 이야기입니다."));
            bookRepository.save(book("별 헤는 밤", "윤동주", "시",
                    "계절이 지나가는 하늘에는 가을로 가득 차 있습니다."));
            bookRepository.save(book("우주 정거장의 하루", "김에이블", "SF",
                    "궤도 위 정거장에서 보내는 평범하지 않은 하루를 기록했습니다."));
        }
    }

    private Book book(String title, String author, String genre, String content) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setGenre(genre);
        book.setContent(content);
        book.setCoverImageUrl("");
        return book;
    }
}