export class BlogList {
  constructor(posts) {
    this.posts = posts;
    this.readPosts = this.getReadPosts();
    this.categories = ['全部', ...new Set(posts.map(post => post.category))];
    this.currentCategory = '全部';
    this.searchQuery = '';
  }

  getReadPosts() {
    try {
      return JSON.parse(localStorage.getItem('read_posts') || '[]');
    } catch {
      return [];
    }
  }

  markAsRead(postId) {
    const readPosts = this.getReadPosts();
    if (!readPosts.includes(postId)) {
      readPosts.push(postId);
      localStorage.setItem('read_posts', JSON.stringify(readPosts));
      this.readPosts = readPosts;
    }
  }

  filterPosts() {
    let filtered = this.posts;
    
    if (this.currentCategory !== '全部') {
      filtered = filtered.filter(post => post.category === this.currentCategory);
    }
    
    if (this.searchQuery.trim()) {
      const query = this.searchQuery.toLowerCase();
      filtered = filtered.filter(post => 
        post.title.toLowerCase().includes(query) ||
        post.excerpt.toLowerCase().includes(query) ||
        post.category.toLowerCase().includes(query)
      );
    }
    
    return filtered;
  }

  render() {
    const filteredPosts = this.filterPosts();
    const blogPostsHTML = filteredPosts.map(post => {
      const isRead = this.readPosts.includes(post.id);
      return `
        <article class="blog-card ${isRead ? 'read' : ''}" data-id="${post.id}">
          <div class="blog-card-header">
            <span class="blog-category">${post.category}</span>
            <span class="blog-date">${post.date}</span>
            ${isRead ? '<span class="read-badge">已读</span>' : ''}
          </div>
          <h3 class="blog-card-title">${post.title}</h3>
          <p class="blog-card-excerpt">${post.excerpt}</p>
          <div class="blog-card-footer">
            <span class="blog-read-time">阅读时长: ${post.readTime}</span>
            <a href="#" class="blog-read-more" data-post-id="${post.id}">阅读全文 →</a>
          </div>
        </article>
      `;
    }).join('');

    const categoryButtons = this.categories.map(cat => `
      <button 
        class="category-btn ${this.currentCategory === cat ? 'active' : ''}"
        data-category="${cat}">
        ${cat}
      </button>
    `).join('');

    return `
      <section class="blog-list" id="blog">
        <div class="container">
          <div class="section-header">
            <h2 class="section-title">最新文章</h2>
            <span class="read-count">已读 ${this.readPosts.length}/${this.posts.length} 篇</span>
          </div>
          
          <div class="filter-bar">
            <div class="search-box">
              <input 
                type="text" 
                id="search-input" 
                placeholder="搜索文章..." 
                value="${this.searchQuery}"
              />
              <span class="search-icon">🔍</span>
            </div>
            <div class="category-filters">
              ${categoryButtons}
            </div>
          </div>

          <div class="results-info">
            找到 <strong>${filteredPosts.length}</strong> 篇文章
          </div>

          <div class="blog-grid">
            ${blogPostsHTML || '<div class="no-results">没有找到匹配的文章</div>'}
          </div>
        </div>
      </section>
    `;
  }

  initReadHandlers() {
    const readLinks = document.querySelectorAll('.blog-read-more');
    readLinks.forEach(link => {
      link.addEventListener('click', (e) => {
        e.preventDefault();
        const postId = parseInt(link.dataset.postId);
        this.markAsRead(postId);
        link.closest('.blog-card').classList.add('read');
        
        const readBadge = link.closest('.blog-card').querySelector('.blog-card-header .read-badge');
        if (!readBadge) {
          const header = link.closest('.blog-card').querySelector('.blog-card-header');
          header.innerHTML += '<span class="read-badge">已读</span>';
        }

        const readCount = document.querySelector('.read-count');
        if (readCount) {
          const currentCount = this.getReadPosts().length;
          readCount.textContent = `已读 ${currentCount}/${this.posts.length} 篇`;
        }
      });
    });
  }

  initFilterHandlers() {
    const searchInput = document.getElementById('search-input');
    if (searchInput) {
      searchInput.addEventListener('input', (e) => {
        this.searchQuery = e.target.value;
        this.updateDisplay();
      });
    }

    const categoryButtons = document.querySelectorAll('.category-btn');
    categoryButtons.forEach(btn => {
      btn.addEventListener('click', (e) => {
        categoryButtons.forEach(b => b.classList.remove('active'));
        btn.classList.add('active');
        this.currentCategory = btn.dataset.category;
        this.updateDisplay();
      });
    });
  }

  updateDisplay() {
    const newHTML = this.render();
    const tempDiv = document.createElement('div');
    tempDiv.innerHTML = newHTML;
    const newContainer = tempDiv.querySelector('.container');
    
    const container = document.querySelector('.blog-list .container');
    if (container && newContainer) {
      container.innerHTML = newContainer.innerHTML;
      this.initReadHandlers();
      this.initFilterHandlers();
    }
  }
}