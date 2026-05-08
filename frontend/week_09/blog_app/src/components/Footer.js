export class Footer {
  render() {
    return `
      <footer class="footer">
        <div class="container">
          <div class="footer-content">
            <div class="footer-section">
              <h3>关于博客</h3>
              <p>这是一个分享前端技术和个人成长心得的技术博客。</p>
            </div>
            <div class="footer-section">
              <h3>快速链接</h3>
              <ul class="footer-links">
                <li><a href="#">首页</a></li>
                <li><a href="#">文章</a></li>
                <li><a href="#">关于</a></li>
              </ul>
            </div>
            <div class="footer-section">
              <h3>联系我</h3>
              <div class="social-links">
                <a href="#" class="social-link">Gitee</a>
              </div>
            </div>
          </div>
          <div class="footer-bottom">
            <p>&copy; 2026 My Blog. All rights reserved.</p>
          </div>
        </div>
      </footer>
    `;
  }
}