export class Header {
  constructor() {
    this.theme = localStorage.getItem('blog_theme') || 'light';
  }

  render() {
    return `
      <header class="header">
        <nav class="nav">
          <div class="logo">My Blog</div>
          <ul class="nav-links">
            <li><a href="#">首页</a></li>
            <li><a href="#blog">文章</a></li>
            <li><a href="#">关于</a></li>
            <li><a href="#">联系我</a></li>
          </ul>
          <button id="theme-toggle" class="theme-toggle" aria-label="切换主题">
            ${this.theme === 'dark' ? '🌙' : '☀️'}
          </button>
        </nav>
      </header>
    `;
  }

  initThemeToggle() {
    const toggleBtn = document.getElementById('theme-toggle');
    if (toggleBtn) {
      toggleBtn.addEventListener('click', () => {
        const currentTheme = localStorage.getItem('blog_theme') || 'light';
        const newTheme = currentTheme === 'light' ? 'dark' : 'light';
        localStorage.setItem('blog_theme', newTheme);
        toggleBtn.textContent = newTheme === 'dark' ? '🌙' : '☀️';
        document.documentElement.setAttribute('data-theme', newTheme);
        
        const readCount = localStorage.getItem('read_posts') 
          ? JSON.parse(localStorage.getItem('read_posts')).length 
          : 0;
        console.log(`已读文章数: ${readCount}`);
      });
    }
  }
}