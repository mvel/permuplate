# Puts the current Permuplate version into the documentation pages.
#
#   PERMUPLATE_VERSION                          the version, wherever it appears in _docs
#   <!-- unreleased --> ... <!-- /unreleased -->  kept until there is a release
#   <!-- released ... -->                       shown once there is a release
#
# The environment variable PERMUPLATE_VERSION holds the latest release. The deploy
# workflow reads it from Maven Central. Without it nothing is released, and the version
# is the one in pom.xml, which is what a build from source installs.
module PermuplateVersion
  RELEASE = ENV["PERMUPLATE_VERSION"].to_s.strip

  def self.released?
    !RELEASE.empty?
  end

  def self.from_pom(source)
    pom = File.read(File.join(source, "pom.xml"))
    pom[%r{<artifactId>permuplate-parent</artifactId>\s*<version>([^<]+)</version>}, 1] or
      raise "No version for permuplate-parent in pom.xml"
  end

  def self.apply(text, source)
    text = text.gsub(/<!-- unreleased -->\n?(.*?)<!-- \/unreleased -->\n?/m) { released? ? "" : Regexp.last_match(1) }
    text = text.gsub(/<!-- released\n(.*?)-->\n?/m) { released? ? Regexp.last_match(1) : "" }
    text.gsub("PERMUPLATE_VERSION", released? ? RELEASE : from_pom(source))
  end
end

Jekyll::Hooks.register :docs, :pre_render do |doc|
  next if doc.data["section"] == "contributing" # explains the marker itself
  doc.content = PermuplateVersion.apply(doc.content, doc.site.source)
end
