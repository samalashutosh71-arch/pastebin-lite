package com.ashu.repositary;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ashu.model.Paste;

public interface PasteRepositary extends JpaRepository<Paste, String> {

}
