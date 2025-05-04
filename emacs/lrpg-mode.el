;;; lrpg mode

(defvar lrpg-keywords nil "lrpg keywords")
(setq lrpg-keywords '("KEYWORDS" "SINGLE" "CLASS" "COMMENT"))

;;(defvar lrpg-constants nil "lrpg constants")
;;(setq lrpg-constants '("end"))

(defvar lrpg-fontlock nil "list for font-lock-defaults")

(setq lrpg-fontlock
      (let (xconstants-regex
            xkeywords-regex
            xfunctions-regex
            xstring-regex
            xnonterm-regex
            xcomment-regex)
        (setq xconstants-regex  (rx ": end"))
        (setq xkeywords-regex (regexp-opt lrpg-keywords 'words))
        (setq xfunctions-regex (regexp-opt '("~code" "~lex")))
        (setq xstring-regex (rx "`" (0+ (or letter "_" "*" ":" "+" "{" "}" digit)) "`"))
        (setq xnonterm-regex (rx (1+ (or letter "_" "'" digit)) (0+ " ") "::="))
        (setq xcomment-regex (rx "##" (1+ not-newline)))
        
        (list (cons xconstants-regex 'font-lock-constant-face)
              (cons xfunctions-regex 'font-lock-function-name-face)
              (cons xkeywords-regex 'font-lock-keyword-face)
              (cons xstring-regex 'font-lock-preprocessor-face)
              (cons xnonterm-regex 'font-lock-variable-name-face)
              (cons xcomment-regex 'font-lock-comment-face)
              )))

(defun prev-line-copy ()
  (save-excursion
    (let ((break nil)
          (content nil))
      (while (and (not break) (= 0 (forward-line -1)))
        (progn
          (setq content
                (string-trim-right
                 (buffer-substring-no-properties (line-beginning-position) (line-end-position))))
          (if content (setq break t))))
      content)))

(defun this-line-copy ()
  (string-trim-right
   (buffer-substring-no-properties (line-beginning-position) (line-end-position))))

(defun lrpg-indent ()
  (let* ((this-content (this-line-copy))
         (base (string-match "::=" this-content))
         (follow (string-match "|" this-content)))
    (if (and (not base) follow)
        (let* ((prev-content (prev-line-copy))
              (prev-base (string-match "::=" prev-content))
              (prev-follow (string-match "|" prev-content))
              (need (if prev-base (- (+ prev-base 2) follow) (- prev-follow follow))))
          (if (not (= 0 need))
              (let ((position (+ (point) need)))
                (beginning-of-line)
                (goto-char (+ (point) follow))
                (if (> need 0)
                    (insert-char ?\s need)
                  (delete-char need))
                (goto-char position)))))))

;;;###autoload
(define-derived-mode lrpg-mode fundamental-mode "lrpg mode"
  "Major mode for LRPG Language"
  (setq font-lock-defaults '((lrpg-fontlock)))
  (setq indent-line-function 'lrpg-indent))

(add-to-list 'auto-mode-alist '("\\.bnf\\'" . lrpg-mode))

;; add the mode to the `features' list
(provide 'lrpg-mode)

