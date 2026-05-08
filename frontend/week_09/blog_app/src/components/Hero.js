export class Hero {
  render() {
    return `
      <section class="hero">
        <div class="hero-content">
          <h1>简民浩的个人博客</h1>
          <p class="hero-subtitle">分享前端技术与成长心得</p>
          <p class="hero-description">
            这里是我记录学习历程、分享技术心得的地方。希望这些内容能对你有所帮助！
          </p>
          <div class="hero-buttons">
            <a href="#blog" class="btn btn-primary">阅读文章</a>
            <a href="#about" class="btn btn-secondary">了解更多</a>
          </div>
        </div>
      </section>
    `;
  }
}